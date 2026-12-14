// REST API for posts. Data is stored in the PostgreSQL table "posts".
const path = require('node:path');
const express = require('express');
const { Pool } = require('pg');

const PORT = 3000;

const pool = new Pool({
  host: 'localhost',
  port: 5433,
  database: 'social_media',
  user: 'postgres',
  // Default password of the local Docker container, used only for study.
  password: process.env.POSTGRES_PASSWORD || 'exam',
});

const app = express();
app.use(express.json());
app.use(express.static(path.join(__dirname, 'public')));

// Returns an error message, or null if the post is valid.
function validatePost({ author, content, likes }) {
  if (typeof author !== 'string' || !author.trim() || author.length > 100) {
    return 'Author must contain 1 to 100 characters';
  }
  if (typeof content !== 'string' || !content.trim()) {
    return 'Content must not be empty';
  }
  if (!Number.isInteger(likes) || likes < 0) {
    return 'Likes must be a whole number, 0 or more';
  }
  return null;
}

// Read all posts
app.get('/items', async (req, res) => {
  const result = await pool.query('SELECT * FROM posts ORDER BY created_at DESC');
  res.json(result.rows);
});

// Read one post
app.get('/items/:id', async (req, res) => {
  const result = await pool.query('SELECT * FROM posts WHERE id = $1', [req.params.id]);
  if (result.rows.length === 0) {
    return res.status(404).json({ error: 'Post not found' });
  }
  res.json(result.rows[0]);
});

// Create a post. The database sets id and created_at.
app.post('/items', async (req, res) => {
  const post = { likes: 0, ...req.body };
  const error = validatePost(post);
  if (error) {
    return res.status(400).json({ error });
  }
  const result = await pool.query(
    'INSERT INTO posts (author, content, likes) VALUES ($1, $2, $3) RETURNING *',
    [post.author, post.content, post.likes],
  );
  res.status(201).json(result.rows[0]);
});

// Update a post
app.put('/items/:id', async (req, res) => {
  const post = { ...req.body };
  const error = validatePost(post);
  if (error) {
    return res.status(400).json({ error });
  }
  const result = await pool.query(
    'UPDATE posts SET author = $1, content = $2, likes = $3 WHERE id = $4 RETURNING *',
    [post.author, post.content, post.likes, req.params.id],
  );
  if (result.rows.length === 0) {
    return res.status(404).json({ error: 'Post not found' });
  }
  res.json(result.rows[0]);
});

// Delete a post
app.delete('/items/:id', async (req, res) => {
  const result = await pool.query('DELETE FROM posts WHERE id = $1', [req.params.id]);
  if (result.rowCount === 0) {
    return res.status(404).json({ error: 'Post not found' });
  }
  res.status(204).end();
});

// Express sends every error from the routes here.
app.use((err, req, res, next) => {
  // PostgreSQL error codes that start with 22 mean wrong data, such as an invalid id.
  if (err.status === 400 || err.code?.startsWith('22')) {
    return res.status(400).json({ error: 'Invalid data' });
  }
  console.error(err);
  res.status(500).json({ error: 'Server error' });
});

// Without this handler a lost database connection would stop the server.
pool.on('error', (err) => console.error('Database connection lost:', err.message));

// 127.0.0.1 makes the server available only on this computer.
app.listen(PORT, '127.0.0.1', (err) => {
  if (err) {
    throw err;
  }
  console.log(`Open http://localhost:${PORT}`);
});
