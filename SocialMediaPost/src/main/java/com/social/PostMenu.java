package com.social;

import com.social.model.Post;
import com.social.repository.PostRepository;
import com.social.repository.RepositoryException;

import java.util.List;
import java.util.Scanner;

/** Console menu for posts. Works with any PostRepository and does not know which database is used. */
public class PostMenu {
    private final PostRepository repository;
    private final Scanner input;

    public PostMenu(PostRepository repository, Scanner input) {
        this.repository = repository;
        this.input = input;
    }

    /** Shows the menu until the user chooses to exit. */
    public void run() {
        while (true) {
            System.out.println();
            System.out.println("1 - Show posts | 2 - Create | 3 - Edit | 4 - Delete | 0 - Exit");
            try {
                switch (ask("Choice: ")) {
                    case "1" -> showPosts(repository.findAll());
                    case "2" -> createPost();
                    case "3" -> editPost();
                    case "4" -> deletePost();
                    case "0" -> { return; }
                    default -> System.out.println("Unknown command");
                }
            } catch (NumberFormatException e) {
                System.out.println("Error: enter a whole number");
            } catch (IllegalArgumentException | RepositoryException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private void showPosts(List<Post> posts) {
        if (posts.isEmpty()) {
            System.out.println("No posts yet");
        }
        for (int i = 0; i < posts.size(); i++) {
            Post post = posts.get(i);
            System.out.printf("%d. %s: %s (likes: %d)%n",
                    i + 1, post.getAuthor(), post.getContent(), post.getLikes());
        }
    }

    private void createPost() {
        Post post = new Post(ask("Author: "), ask("Content: "));
        repository.save(post);
        // Read the post back to show that it is really in the database.
        System.out.println("Created: " + repository.findById(post.getId()).orElseThrow());
    }

    private void editPost() {
        Post post = choosePost();
        post.setContent(ask("New content: "));
        post.setLikes(Integer.parseInt(ask("Likes: ")));
        System.out.println(repository.update(post) ? "Updated" : "Post not found");
    }

    private void deletePost() {
        Post post = choosePost();
        System.out.println(repository.deleteById(post.getId()) ? "Deleted" : "Post not found");
    }

    /** Shows all posts and returns the one whose number the user enters. */
    private Post choosePost() {
        List<Post> posts = repository.findAll();
        showPosts(posts);
        int number = Integer.parseInt(ask("Post number: "));
        if (number < 1 || number > posts.size()) {
            throw new IllegalArgumentException("There is no post with this number");
        }
        return posts.get(number - 1);
    }

    private String ask(String question) {
        System.out.print(question);
        return input.nextLine().trim();
    }
}
