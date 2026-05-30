const express = require('express');
const db      = require('./db');

const app = express();
app.use(express.json());

//GET
app.get('/personas', (req, res) => {
  db.query('SELECT * FROM personas', (err, results) => {
    if (err) return res.status(500).json({ error: err.message });
    res.json(results);
  });
});

// GET - ID
app.get('/personas/:id', (req, res) => {
  db.query(
    'SELECT * FROM personas WHERE id = ?',
    [req.params.id],
    (err, results) => {
      if (err) return res.status(500).json({ error: err.message });
      if (results.length === 0)
        return res.status(404).json({ mensaje: 'Persona no encontrada' });
      res.json(results[0]);
    }
  );
});

// POST 
app.post('/personas', (req, res) => {
  const { nombre, elemento } = req.body;
  db.query(
    'INSERT INTO personas (nombre, elemento) VALUES (?, ?)',
    [nombre, elemento],
    (err, result) => {
      if (err) return res.status(500).json({ error: err.message });
      res.status(201).json({ mensaje: 'Persona creada', id: result.insertId });
    }
  );
});

// PUT 
app.put('/personas/:id', (req, res) => {
  const { nombre, elemento, obtenida } = req.body;
  db.query(
    'UPDATE personas SET nombre = ?, elemento = ?, obtenida = ? WHERE id = ?',
    [nombre, elemento, obtenida, req.params.id],
    (err, result) => {
      if (err) return res.status(500).json({ error: err.message });
      if (result.affectedRows === 0)
        return res.status(404).json({ mensaje: 'Persona no encontrada' });
      res.json({ mensaje: 'Persona actualizada' });
    }
  );
});

// DELETE 
app.delete('/personas/:id', (req, res) => {
  db.query(
    'DELETE FROM personas WHERE id = ?',
    [req.params.id],
    (err, result) => {
      if (err) return res.status(500).json({ error: err.message });
      if (result.affectedRows === 0)
        return res.status(404).json({ mensaje: 'Persona no encontrada' });
      res.json({ mensaje: 'Persona eliminada' });
    }
  );
});

const PORT = 3000;
app.listen(PORT, () => {
  console.log(`Servidor corriendo en http://localhost:${PORT}`);
});