const router = require('express').Router();
const db = require('../db');
const { auth, requireRole } = require('../middleware/auth');
const { wrap } = require('../utils');

router.use(auth);

function validate(b) {
  const nama = (b.nama_paket || '').trim();
  const harga = Number(b.harga);
  const hari = Number(b.estimasi_hari);
  if (!nama) return 'Nama paket wajib diisi';
  if (!(harga > 0)) return 'Harga harus lebih dari 0';
  if (!Number.isInteger(hari) || hari <= 0) return 'Estimasi hari harus bilangan bulat lebih dari 0';
  return null;
}

// READ + SEARCH (?search=kata)
router.get('/', wrap(async (req, res) => {
  const search = (req.query.search || '').trim();
  const [rows] = await db.query(
    'SELECT * FROM service_types WHERE is_active = 1 AND nama_paket LIKE ? ORDER BY id',
    [`%${search}%`]
  );
  res.json(rows);
}));

router.get('/:id', wrap(async (req, res) => {
  const [rows] = await db.query('SELECT * FROM service_types WHERE id = ?', [req.params.id]);
  if (!rows[0]) return res.status(404).json({ message: 'Layanan tidak ditemukan' });
  res.json(rows[0]);
}));

// CREATE (Admin)
router.post('/', requireRole('ADMIN'), wrap(async (req, res) => {
  const err = validate(req.body || {});
  if (err) return res.status(400).json({ message: err });
  const { nama_paket, deskripsi, harga, estimasi_hari } = req.body;
  try {
    const [r] = await db.query(
      'INSERT INTO service_types (nama_paket, deskripsi, harga, estimasi_hari) VALUES (?,?,?,?)',
      [nama_paket.trim(), deskripsi || null, harga, estimasi_hari]
    );
    res.status(201).json({ id: r.insertId, message: 'Layanan ditambahkan' });
  } catch (e) {
    if (e.code === 'ER_DUP_ENTRY') return res.status(409).json({ message: 'Nama paket sudah ada' });
    throw e;
  }
}));

// UPDATE (Admin)
router.put('/:id', requireRole('ADMIN'), wrap(async (req, res) => {
  const err = validate(req.body || {});
  if (err) return res.status(400).json({ message: err });
  const { nama_paket, deskripsi, harga, estimasi_hari } = req.body;
  try {
    const [r] = await db.query(
      'UPDATE service_types SET nama_paket=?, deskripsi=?, harga=?, estimasi_hari=? WHERE id=?',
      [nama_paket.trim(), deskripsi || null, harga, estimasi_hari, req.params.id]
    );
    if (r.affectedRows === 0) return res.status(404).json({ message: 'Layanan tidak ditemukan' });
    res.json({ message: 'Layanan diperbarui' });
  } catch (e) {
    if (e.code === 'ER_DUP_ENTRY') return res.status(409).json({ message: 'Nama paket sudah ada' });
    throw e;
  }
}));

// DELETE (Admin): hapus, atau nonaktifkan jika sudah dipakai pesanan
router.delete('/:id', requireRole('ADMIN'), wrap(async (req, res) => {
  try {
    const [r] = await db.query('DELETE FROM service_types WHERE id = ?', [req.params.id]);
    if (r.affectedRows === 0) return res.status(404).json({ message: 'Layanan tidak ditemukan' });
    res.json({ message: 'Layanan dihapus' });
  } catch (e) {
    if (e.code === 'ER_ROW_IS_REFERENCED_2') {
      await db.query('UPDATE service_types SET is_active = 0 WHERE id = ?', [req.params.id]);
      return res.json({ message: 'Layanan sudah dipakai pesanan, jadi dinonaktifkan' });
    }
    throw e;
  }
}));

module.exports = router;