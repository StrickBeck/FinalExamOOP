package com.social;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.social.repository.MongoPostRepository;
import com.social.repository.PostRepository;
import com.social.repository.PostgresPostRepository;
import org.postgresql.ds.PGSimpleDataSource;

import java.util.Scanner;

/** Starts the application and chooses the database. */
public class Main {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.print("Choose a database (1 - PostgreSQL, 2 - MongoDB) [1]: ");
        boolean useMongo = input.nextLine().trim().equals("2");

        // The only place that depends on the database. PostMenu works with both.
        PostRepository repository = useMongo ? createMongoRepository() : createPostgresRepository();
        System.out.println("Using " + repository.getClass().getSimpleName());

        new PostMenu(repository, input).run();
    }

    private static PostRepository createPostgresRepository() {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();
        dataSource.setUrl("jdbc:postgresql://localhost:5433/social_media");
        dataSource.setUser("postgres");
        // Default password of the local Docker container, used only for study.
        dataSource.setPassword(System.getenv().getOrDefault("POSTGRES_PASSWORD", "exam"));
        return new PostgresPostRepository(dataSource);
    }

    private static PostRepository createMongoRepository() {
        // Fail after 3 seconds instead of 30 if MongoDB is not running.
        MongoClient client = MongoClients.create("mongodb://localhost:27017/?serverSelectionTimeoutMS=3000");
        return new MongoPostRepository(client.getDatabase("social_media").getCollection("posts"));
    }
}
