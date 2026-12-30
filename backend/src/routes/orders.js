const router = require('express').Router();
const db = require('../db');
const upload = require('../middleware/upload');
const { auth, requireRole } = require('../middleware/auth');
const { wrap, removeFile } = require('../utils');

router.use(auth);

// ambil order; Customer hanya boleh miliknya sendiri, Admin boleh semua
async function getOrderFor(req, id) {
  const [rows] = await db.query(
    `SELECT o.*, s.nama_paket, s.harga, u.nama AS nama_pelanggan
     FROM orders o
     JOIN service_types s ON s.id = o.service_type_id
     JOIN users u ON u.id = o.user_id
     WHERE o.id = ?`, [id]);
  const o = rows[0];
  if (!o) return null;
  if (req.user.role !== 'ADMIN' && o.user_id !== req.user.id) return null;
  return o;
}

// CREATE (multipart: service_type_id, merek_sepatu, catatan, foto)
router.post('/', requireRole('CUSTOMER'), upload.single('foto'), wrap(async (req, res) => {
  const { service_type_id, merek_sepatu, catatan } = req.body || {};
  const file = req.file;
  const fail = (code, message) => {
    if (file) removeFile(file.filename);
    return res.status(code).json({ message });
  };

  if (!file) return fail(400, 'Foto sepatu wajib dilampirkan');
  if (!service_type_id) return fail(400, 'Layanan wajib dipilih');
  if (!merek_sepatu || !merek_sepatu.trim()) return fail(400, 'Merek sepatu wajib diisi');

  const [svc] = await db.query('SELECT id FROM service_types WHERE id = ? AND is_active = 1', [service_type_id]);
  if (!svc[0]) return fail(400, 'Layanan tidak ditemukan');

  const conn = await db.getConnection();
  try {
    await conn.beginTransaction();
    const [r] = await conn.query(
      'INSERT INTO orders (user_id, service_type_id, merek_sepatu, catatan, foto_awal_path) VALUES (?,?,?,?,?)',
      [req.user.id, service_type_id, merek_sepatu.trim(), catatan || null, file.filename]
    );
    await conn.query(
      'INSERT INTO tracking_logs (order_id, catatan_progres, before_photo_path) VALUES (?,?,?)',
      [r.insertId, 'Pesanan diterima, menunggu diproses', file.filename]
    );
    await conn.commit();
    res.status(201).json({ id: r.insertId, message: 'Pesanan berhasil dibuat' });
  } catch (e) {
    await conn.rollback();
    removeFile(file.filename);
    throw e;
  } finally {
    conn.release();
  }
}));

// READ: pesanan milik sendiri
router.get('/', requireRole('CUSTOMER'), wrap(async (req, res) => {
  const [rows] = await db.query(
    `SELECT o.*, s.nama_paket
     FROM orders o JOIN service_types s ON s.id = o.service_type_id
     WHERE o.user_id = ? ORDER BY o.created_at DESC`, [req.user.id]);
  res.json(rows);
}));

// READ detail
router.get('/:id', wrap(async (req, res) => {
  const o = await getOrderFor(req, req.params.id);
  if (!o) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
  res.json(o);
}));

// UPDATE catatan (hanya PENDING)
router.put('/:id', requireRole('CUSTOMER'), wrap(async (req, res) => {
  const o = await getOrderFor(req, req.params.id);
  if (!o) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
  if (o.status !== 'PENDING') {
    return res.status(400).json({ message: 'Pesanan sudah diproses, tidak bisa diubah' });
  }
  await db.query('UPDATE orders SET catatan = ? WHERE id = ?', [(req.body || {}).catatan || null, o.id]);
  res.json({ message: 'Catatan diperbarui' });
}));

// DELETE / batalkan (hanya PENDING)
router.delete('/:id', requireRole('CUSTOMER'), wrap(async (req, res) => {
  const o = await getOrderFor(req, req.params.id);
  if (!o) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
  if (o.status !== 'PENDING') {
    return res.status(400).json({ message: 'Pesanan sudah diproses, tidak bisa dibatalkan' });
  }
  await db.query('DELETE FROM orders WHERE id = ?', [o.id]); // tracking_logs ikut terhapus (CASCADE)
  res.json({ message: 'Pesanan dibatalkan' });
}));

// READ tracking (Customer pemilik / Admin)
router.get('/:id/tracking', wrap(async (req, res) => {
  const o = await getOrderFor(req, req.params.id);
  if (!o) return res.status(404).json({ message: 'Pesanan tidak ditemukan' });
  const [rows] = await db.query(
    'SELECT * FROM tracking_logs WHERE order_id = ? ORDER BY created_at ASC, id ASC', [o.id]);
  res.json(rows);
}));

module.exports = router;