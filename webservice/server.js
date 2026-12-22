const express = require('express');
const { DatabaseSync } = require('node:sqlite'); // Node 24

const db = new DatabaseSync(__dirname + '/datos.db'); // archivo en disco
db.exec(`CREATE TABLE IF NOT EXISTS usuario_instagram (
  id_dispositivo TEXT PRIMARY KEY,
  id_usuario_instagram TEXT NOT NULL
)`);
const guardar = db.prepare(`INSERT INTO usuario_instagram VALUES (?, ?)
  ON CONFLICT(id_dispositivo)
  DO UPDATE SET id_usuario_instagram = excluded.id_usuario_instagram`);

const app = express();
app.use(express.urlencoded({ extended: false }), express.json());

app.post('/registrar-usuario', (req, res) => {
  const { id_dispositivo, id_usuario_instagram } = req.body || {};
  const valido = v => typeof v === 'string' && v.trim() !== '';
  if (!valido(id_dispositivo) || !valido(id_usuario_instagram)) {
    return res.status(400).json({ error: 'Faltan id_dispositivo o id_usuario_instagram' });
  }
  guardar.run(id_dispositivo.trim(), id_usuario_instagram.trim());
  res.json({ id_dispositivo, id_usuario_instagram });
});

app.listen(process.env.PORT || 3000, () => console.log('Servicio listo'));
