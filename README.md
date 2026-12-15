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

Choose one option: with Docker or without it.

### Option A: with Docker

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

### Option B: without Docker

Install these programs:

- [PostgreSQL](https://www.postgresql.org/download/) 13 or newer. The Windows installer includes pgAdmin 4. Remember the password and the port that you set (the default port is 5432).
- [MongoDB Community Server](https://www.mongodb.com/try/download/community) and [MongoDB Compass](https://www.mongodb.com/try/download/compass).

pgAdmin and Compass only show and edit the data. The PostgreSQL and MongoDB servers must also be running.

**PostgreSQL in pgAdmin:**

1. Connect to your server with the password from the installation.
2. Right-click **Databases**, choose **Create > Database**, enter the name `social_media` and save.
3. Select `social_media` and open **Tools > Query Tool**.
4. Open the file `db/schema.sql` and press **F5**. This creates the table `posts`.

**MongoDB in Compass:**

1. Connect to `mongodb://localhost:27017`.
2. Click **Create database**. Enter the database name `social_media` and the collection name `posts`.

**Port and password of PostgreSQL:**

1. The project uses port 5433. If your port is different, for example 5432, change `5433` in two files: `SocialMediaPost/src/main/java/com/social/Main.java` and `web-app/server.js`.
2. The project uses the password `exam`. If your password is different, do not write it in the code. Set the environment variable `POSTGRES_PASSWORD`:
   - Java: in IntelliJ IDEA open **Run > Edit Configurations**, select `Main` and add `POSTGRES_PASSWORD=your_password` to **Environment variables**.
   - Web: before `npm start`, run this command in the same PowerShell window:

     ```powershell
     $env:POSTGRES_PASSWORD = "your_password"
     ```

## Run

Start the databases after a reboot. With Docker:

```powershell
docker start exam-postgres exam-mongo
```

Without Docker, PostgreSQL and MongoDB usually start with Windows as services.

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
