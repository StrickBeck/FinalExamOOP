# Post in a Social Media App

CRUD application for posts: a Java console program and a web application.

| Folder | Contents |
|---|---|
| `db` | PostgreSQL table definition |
| `SocialMediaPost` | Java application, Repository Pattern, PostgreSQL and MongoDB |
| `web-app` | Node.js REST API and web page, PostgreSQL |

## Post

| Field | Type | Rule |
|---|---|---|
| `id` | UUID | unique |
| `author` | text | 1 to 100 characters |
| `content` | text | not empty |
| `likes` | integer | 0 or more |
| `created_at` | date and time | set when the post is created |

MongoDB stores the id in the `_id` field.

## Create the databases (once)

Requires Docker Desktop. Run from the project folder:

```powershell
docker run -d --name exam-postgres -e POSTGRES_PASSWORD=exam -e POSTGRES_DB=social_media -p 5433:5432 -v exam-postgres-data:/var/lib/postgresql postgres:18
docker run -d --name exam-mongo -p 27017:27017 -v exam-mongo-data:/data/db mongo:8
```

Wait about 10 seconds, then create the table and the collection:

```powershell
docker cp db\schema.sql exam-postgres:/schema.sql
docker exec exam-postgres psql -U postgres -d social_media -f /schema.sql
docker exec exam-mongo mongosh social_media --quiet --eval "db.createCollection('posts')"
```

The password `exam` is only for this local study database.

## Run

Start the databases after a reboot:

```powershell
docker start exam-postgres exam-mongo
```

**Java:** open `SocialMediaPost` in IntelliJ IDEA and run `com.social.Main`. Choose 1 for PostgreSQL or 2 for MongoDB.

**Web:**

```powershell
cd web-app
npm install
npm start
```

Open http://localhost:3000.

## REST API

| Method | Path | Action |
|---|---|---|
| GET | `/items` | Read all posts |
| GET | `/items/:id` | Read one post |
| POST | `/items` | Create a post |
| PUT | `/items/:id` | Update a post |
| DELETE | `/items/:id` | Delete a post |
