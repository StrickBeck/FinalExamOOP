// Web page logic: sends requests to the REST API and shows the posts.
const form = document.getElementById('post-form');
const formTitle = document.getElementById('form-title');
const authorInput = document.getElementById('author');
const contentInput = document.getElementById('content');
const saveButton = document.getElementById('save-button');
const cancelButton = document.getElementById('cancel-button');
const message = document.getElementById('message');
const postList = document.getElementById('posts');
const postTemplate = document.getElementById('post-template');

let editedPost = null; // the post being edited, or null when creating a new one

// Sends a request to the API and returns the response data.
async function request(url, method = 'GET', body) {
  const response = await fetch(url, {
    method,
    headers: { 'Content-Type': 'application/json' },
    body: body && JSON.stringify(body),
  });
  const data = response.status === 204 ? null : await response.json();
  if (!response.ok) {
    throw new Error(data.error);
  }
  return data;
}

// Runs an action, then refreshes the list. Shows the error text if something fails.
async function run(action) {
  message.textContent = '';
  try {
    await action();
    showPosts(await request('/items'));
  } catch (error) {
    message.textContent = error.message;
  }
}

function showPosts(posts) {
  if (posts.length === 0) {
    postList.textContent = 'No posts yet';
    return;
  }
  postList.replaceChildren(...posts.map(createPostCard));
}

// Copies the card from index.html and fills it with the post.
// textContent shows user text as plain text, so HTML inside a post cannot run.
function createPostCard(post) {
  const card = postTemplate.content.cloneNode(true);
  card.querySelector('.post-author').textContent = post.author;
  card.querySelector('.post-date').textContent = new Date(post.created_at).toLocaleString('en-GB');
  card.querySelector('.post-content').textContent = post.content;

  const likeButton = card.querySelector('.like-button');
  likeButton.textContent = `Like (${post.likes})`;
  likeButton.onclick = () => run(() => likePost(post));
  card.querySelector('.edit-button').onclick = () => startEditing(post);
  card.querySelector('.delete-button').onclick = () => run(() => deletePost(post));
  return card;
}

function likePost(post) {
  return request(`/items/${post.id}`, 'PUT', { ...post, likes: post.likes + 1 });
}

async function deletePost(post) {
  if (!confirm('Delete this post?')) {
    return;
  }
  await request(`/items/${post.id}`, 'DELETE');
  if (editedPost?.id === post.id) {
    resetForm();
  }
}

async function savePost() {
  const post = { author: authorInput.value, content: contentInput.value };
  if (editedPost) {
    // Read the current likes, because they could change while the form was open.
    const { likes } = await request(`/items/${editedPost.id}`);
    await request(`/items/${editedPost.id}`, 'PUT', { ...post, likes });
  } else {
    await request('/items', 'POST', post);
  }
  resetForm();
}

function startEditing(post) {
  editedPost = post;
  authorInput.value = post.author;
  contentInput.value = post.content;
  formTitle.textContent = 'Edit post';
  saveButton.textContent = 'Save';
  cancelButton.hidden = false;
  contentInput.focus();
}

function resetForm() {
  editedPost = null;
  form.reset();
  formTitle.textContent = 'New post';
  saveButton.textContent = 'Publish';
  cancelButton.hidden = true;
}

form.addEventListener('submit', (event) => {
  event.preventDefault();
  run(savePost);
});
cancelButton.addEventListener('click', resetForm);

run(() => {}); // show the posts when the page opens
