const router = require('express').Router();
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const db = require('../db');
const { auth } = require('../middleware/auth');
const { wrap } = require('../utils');

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function issueTokens(user) {
  const accessToken = jwt.sign(
    { id: user.id, role: user.role },
    process.env.JWT_ACCESS_SECRET,
    { expiresIn: process.env.ACCESS_EXPIRES || '15m' }
  );
  const refreshToken = jwt.sign(
    { id: user.id },
    process.env.JWT_REFRESH_SECRET,
    { expiresIn: process.env.REFRESH_EXPIRES || '7d' }
  );
  return { accessToken, refreshToken };
}

const publicUser = (u) => ({
  id: u.id, nama: u.nama, email: u.email, no_hp: u.no_hp, role: u.role,
});

// REGISTER (Create)
router.post('/register', wrap(async (req, res) => {
  const { nama, email, password, no_hp } = req.body || {};
  if (!nama || !nama.trim()) return res.status(400).json({ message: 'Nama wajib diisi' });
  if (!email || !EMAIL_RE.test(email)) return res.status(400).json({ message: 'Format email tidak valid' });
  if (!password || password.length < 6) return res.status(400).json({ message: 'Password minimal 6 karakter' });

  const hash = await bcrypt.hash(password, 10);
  try {
    await db.query(
      'INSERT INTO users (nama, email, password, no_hp, role) VALUES (?,?,?,?,?)',
      [nama.trim(), email.trim().toLowerCase(), hash, no_hp || null, 'CUSTOMER']
    );
  } catch (e) {
    if (e.code === 'ER_DUP_ENTRY') return res.status(409).json({ message: 'Email sudah terdaftar' });
    throw e;
  }
  res.status(201).json({ message: 'Registrasi berhasil' });
}));

// LOGIN (Read) -> access token + refresh token
router.post('/login', wrap(async (req, res) => {
  const { email, password } = req.body || {};
  if (!email || !password) return res.status(400).json({ message: 'Email dan password wajib diisi' });

  const [rows] = await db.query('SELECT * FROM users WHERE email = ?', [email.trim().toLowerCase()]);
  const user = rows[0];
  if (!user || !(await bcrypt.compare(password, user.password))) {
    return res.status(401).json({ message: 'Email atau password salah' });
  }
  res.json({ ...issueTokens(user), user: publicUser(user) });
}));

// REFRESH TOKEN
router.post('/refresh', wrap(async (req, res) => {
  const { refreshToken } = req.body || {};
  if (!refreshToken) return res.status(400).json({ message: 'Refresh token wajib diisi' });

  let payload;
  try {
    payload = jwt.verify(refreshToken, process.env.JWT_REFRESH_SECRET);
  } catch (e) {
    return res.status(401).json({ message: 'Refresh token tidak valid atau kedaluwarsa' });
  }
  const [rows] = await db.query('SELECT * FROM users WHERE id = ?', [payload.id]);
  if (!rows[0]) return res.status(401).json({ message: 'User tidak ditemukan' });
  res.json({ ...issueTokens(rows[0]), user: publicUser(rows[0]) });
}));

// PROFIL (Read)
router.get('/me', auth, wrap(async (req, res) => {
  const [rows] = await db.query('SELECT * FROM users WHERE id = ?', [req.user.id]);
  if (!rows[0]) return res.status(404).json({ message: 'User tidak ditemukan' });
  res.json(publicUser(rows[0]));
}));

// PROFIL (Update)
router.put('/me', auth, wrap(async (req, res) => {
  const { nama, no_hp } = req.body || {};
  if (!nama || !nama.trim()) return res.status(400).json({ message: 'Nama wajib diisi' });
  await db.query('UPDATE users SET nama = ?, no_hp = ? WHERE id = ?', [nama.trim(), no_hp || null, req.user.id]);
  const [rows] = await db.query('SELECT * FROM users WHERE id = ?', [req.user.id]);
  res.json(publicUser(rows[0]));
}));

module.exports = router;