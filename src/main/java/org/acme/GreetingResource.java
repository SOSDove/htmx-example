package org.acme;

import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Path("/")
public class GreetingResource {

    @Inject
    Template index;
    
    @Inject
    Template searchResults;
    
    @Inject
    Template todoItem;
    
    @Inject
    Template todoList;
    
    @Inject
    Template notification;

    // In-memory data store for demo purposes
    private static final Map<String, TodoItem> todos = new ConcurrentHashMap<>();
    
    static {
        // Initialize with some sample data
        todos.put("1", new TodoItem("1", "Learn HTMX", false));
        todos.put("2", new TodoItem("2", "Build hybrid app", false));
        todos.put("3", new TodoItem("3", "Master Tailwind CSS", true));
    }

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance index() {
        return index.data("todos", todos.values())
                   .data("timestamp", LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    @POST
    @Path("/search")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance search(@FormParam("query") String query) {
        List<TodoItem> results = todos.values().stream()
            .filter(todo -> todo.getText().toLowerCase().contains(query.toLowerCase()))
            .collect(Collectors.toList());
        
        return searchResults.data("results", results)
                           .data("query", query);
    }

    @POST
    @Path("/todos")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance addTodo(@FormParam("text") String text) {
        if (text != null && !text.trim().isEmpty()) {
            String id = String.valueOf(System.currentTimeMillis());
            TodoItem newTodo = new TodoItem(id, text.trim(), false);
            todos.put(id, newTodo);
            
            // Send WebSocket notification
            NotificationWebSocket.broadcastTodoAdded(text.trim());
        }
        
        return todoList.data("todos", todos.values());
    }

    @PUT
    @Path("/todos/{id}/toggle")
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance toggleTodo(@PathParam("id") String id) {
        TodoItem todo = todos.get(id);
        if (todo != null) {
            todo.setCompleted(!todo.isCompleted());
            // Send WebSocket notification
            NotificationWebSocket.broadcastTodoUpdate(todo.getText(), todo.isCompleted());
        }
        
        return todoItem.data("todo", todo);
    }

    @DELETE
    @Path("/todos/{id}")
    @Produces(MediaType.TEXT_HTML)
    public String deleteTodo(@PathParam("id") String id) {
        TodoItem todo = todos.remove(id);
        if (todo != null) {
            // Send WebSocket notification
            NotificationWebSocket.broadcastTodoDeleted(todo.getText());
            return ""; // Return empty string to remove the element
        }
        return ""; // Return empty string if todo not found
    }


    public static class TodoItem {
        private String id;
        private String text;
        private boolean completed;

        public TodoItem(String id, String text, boolean completed) {
            this.id = id;
            this.text = text;
            this.completed = completed;
        }

        // Getters and setters
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
        public boolean isCompleted() { return completed; }
        public void setCompleted(boolean completed) { this.completed = completed; }
    }
}
