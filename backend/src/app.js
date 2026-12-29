require('dotenv').config();
const express = require('express');
const cors = require('cors');
const path = require('path');

const app = express();
app.use(cors());
app.use(express.json());
app.use('/uploads', express.static(path.join(__dirname, '..', 'uploads')));

app.get('/api/health', (req, res) => res.json({ status: 'ok' }));

// routes dipasang per sprint:
// app.use('/api/auth', require('./routes/auth'));

app.use((err, req, res, next) => {
  console.error(err);
  res.status(err.status || 400).json({ message: err.message || 'Terjadi kesalahan' });
});

app.listen(process.env.PORT || 3000, () => console.log('API jalan'));