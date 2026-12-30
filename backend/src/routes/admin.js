const router = require('express').Router();
const db = require('../db');
const upload = require('../middleware/upload');
const { auth, requireRole } = require('../middleware/auth');
const { wrap, removeFile } = require('../utils');

router.use(auth, requireRole('ADMIN'));

const STATUSES = ['PENDING', 'IN_PROGRESS', 'READY_PICKUP', 'COMPLETED'];
const NEXT = { PENDING: 'IN_PROGRESS', IN_PROGRESS: 'READY_PICKUP', READY_PICKUP: 'COMPLETED' };

const photoUpload = upload.fields([{ name: 'before', maxCount: 1 }, { name: 'after', maxCount: 1 }]);
const uploadedNames = (req) => Object.values(req.files || {}).flat().map((f) => f.filename);
const cleanup = (req) => uploadedNames(req).forEach(removeFile);

// READ semua pesanan + SEARCH/FILTER (?status=&search=)
router.get('/orders', wrap(async (req, res) => {
  const { status } = req.query;
  const search = (req.query.search || '').trim();
  if (status && !STATUSES.includes(status)) {
    return res.status(400).json({ message: 'Status tidak valid' });
  }
  const where = [];
  const params = [];
  if (status) { where.push('o.status = ?'); params.push(status); }
  if (search) {
    where.push('(o.merek_sepatu LIKE ? OR u.nama LIKE ?)');
    params.push(`%${search}%`, `%${search}%`);
  }
  const [rows] = await db.query(
    `SELECT o.*, s.nama_paket, u.nama AS nama_pelanggan
     FROM orders o
     JOIN service_types s ON s.id = o.service_type_id
     JOIN users u ON u.id = o.user_id
     ${where.length ? 'WHERE ' + where.join(' AND ') : ''}
     ORDER BY o.created_at DESC`, params);
  res.json(rows);
}));

// UPDATE status (berurutan)
router.patch('/orders/:id/status', wrap(async (req, res) => {
  const { status } = req.body || {};
  const [rows] = await db.query('SELECT * FROM orders WHERE id = ?', [req.params.id]);
  const o = rows[0];
  if (!o) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
  if (NEXT[o.status] !== status) {
    return res.status(400).json({ message: `Status harus berurutan. Setelah ${o.status} adalah ${NEXT[o.status] || '(selesai)'}` });
  }
  await db.query('UPDATE orders SET status = ? WHERE id = ?', [status, o.id]); // updated_at otomatis
  res.json({ message: 'Status diperbarui', status });
}));

// CREATE tracking (multipart: catatan_progres, before, after)
router.post('/orders/:id/tracking', photoUpload, wrap(async (req, res) => {
  const catatan = ((req.body || {}).catatan_progres || '').trim();
  if (!catatan) { cleanup(req); return res.status(400).json({ message: 'Catatan progres wajib diisi' }); }

  const [rows] = await db.query('SELECT id FROM orders WHERE id = ?', [req.params.id]);
  if (!rows[0]) { cleanup(req); return res.status(404).json({ message: 'Pesanan tidak ditemukan' }); }

  const before = req.files?.before?.[0]?.filename || null;
  const after = req.files?.after?.[0]?.filename || null;
  const [r] = await db.query(
    'INSERT INTO tracking_logs (order_id, catatan_progres, before_photo_path, after_photo_path) VALUES (?,?,?,?)',
    [req.params.id, catatan, before, after]
  );
  res.status(201).json({ id: r.insertId, message: 'Tracking ditambahkan' });
}));

// UPDATE tracking (catatan dan/atau ganti foto)
router.put('/tracking/:id', photoUpload, wrap(async (req, res) => {
  const [rows] = await db.query('SELECT * FROM tracking_logs WHERE id = ?', [req.params.id]);
  const log = rows[0];
  if (!log) { cleanup(req); return res.status(404).json({ message: 'Log tidak ditemukan' }); }

  const catatan = ((req.body || {}).catatan_progres ?? log.catatan_progres).trim();
  if (!catatan) { cleanup(req); return res.status(400).json({ message: 'Catatan progres wajib diisi' }); }

  const newBefore = req.files?.before?.[0]?.filename;
  const newAfter = req.files?.after?.[0]?.filename;
  await db.query(
    'UPDATE tracking_logs SET catatan_progres=?, before_photo_path=?, after_photo_path=? WHERE id=?',
    [catatan, newBefore || log.before_photo_path, newAfter || log.after_photo_path, log.id]
  );
  if (newBefore && log.before_photo_path) removeFile(log.before_photo_path);
  if (newAfter && log.after_photo_path) removeFile(log.after_photo_path);
  res.json({ message: 'Tracking diperbarui' });
}));

module.exports = router;