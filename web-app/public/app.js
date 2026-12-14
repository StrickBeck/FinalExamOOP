// Web page logic: sends requests to the REST API and shows the posts.
const form = document.getElementById('post-form');
const formTitle = document.getElementById('form-title');
const authorInput = document.getElementById('author');
const contentInput = document.getElementById('content');
const saveButton = document.getElementById('save-button');
const cancelButton = document.getElementById('cancel-button');
const message = document.getElementById('message');
const postList = document.getElementById('posts');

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

// textContent shows user text as plain text, so HTML inside a post cannot run.
function createElement(tag, className, text) {
  const element = document.createElement(tag);
  element.className = className;
  element.textContent = text;
  return element;
}

function createButton(text, className, onClick) {
  const button = createElement('button', className, text);
  button.type = 'button';
  button.addEventListener('click', onClick);
  return button;
}

function createPostCard(post) {
  const actions = createElement('div', 'post-actions', '');
  actions.append(
    createButton(`Like (${post.likes})`, 'secondary', () => run(() => likePost(post))),
    createButton('Edit', 'secondary', () => startEditing(post)),
    createButton('Delete', 'danger', () => run(() => deletePost(post))),
  );

  const card = document.createElement('article');
  card.append(
    createElement('strong', 'post-author', post.author),
    createElement('span', 'post-date', new Date(post.created_at).toLocaleString('en-GB')),
    createElement('p', 'post-content', post.content),
    actions,
  );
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
