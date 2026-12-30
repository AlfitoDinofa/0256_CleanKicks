const fs = require('fs');
const path = require('path');

const uploadsDir = path.join(__dirname, '..', 'uploads');

const wrap = (fn) => (req, res, next) =>
  Promise.resolve(fn(req, res, next)).catch(next);

const removeFile = (name) => {
  if (name) fs.unlink(path.join(uploadsDir, name), () => {});
};

module.exports = { wrap, removeFile };