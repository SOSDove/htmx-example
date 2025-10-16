# HTMX Hybrid Rendering Demo

This project demonstrates the power of **HTMX** combined with **Tailwind CSS** and **Quarkus** to create a hybrid-rendered web application that showcases:

- **Server-side initial hydration** - Full page rendered on the server
- **HTMX-powered dynamic updates** - Targeted HTML fragment updates without full page reloads
- **Modern UI with Tailwind CSS** - Beautiful, responsive design
- **Real-time interactions** - Live search, dynamic forms, and notifications

## 🚀 Features

### Hybrid Rendering Architecture
- **Initial Load**: Complete server-side rendering with Qute templates
- **Dynamic Updates**: HTMX fragments for targeted DOM updates
- **No JavaScript Framework**: Pure HTML + HTMX + Server-side logic

### Interactive Features
- **Live Search**: Real-time todo filtering with 300ms debounce
- **Todo Management**: Add, toggle, and delete todos with instant updates
- **Live Notifications**: Real-time activity feed with auto-refresh
- **Smooth Animations**: CSS transitions and HTMX-powered animations

### Technical Stack
- **Backend**: Quarkus (Java) with REST endpoints
- **Templating**: Qute templates for server-side rendering
- **Frontend**: HTMX for dynamic updates + Tailwind CSS for styling
- **Data**: In-memory storage (demo purposes)

## 🏃‍♂️ Running the Application

### Development Mode
```bash
./mvnw compile quarkus:dev
```

The application will be available at: http://localhost:8080

### Production Build
```bash
./mvnw package
java -jar target/quarkus-app/quarkus-run.jar
```

### Native Executable
```bash
./mvnw package -Pnative
./target/htmx-example-1.0.0-SNAPSHOT-runner
```

## 🎯 HTMX Patterns Demonstrated

### 1. Targeted Updates
```html
<!-- Search results update only the search container -->
<form hx-post="/search" hx-target="#search-results">
```

### 2. Form Submissions
```html
<!-- Add todo form updates the entire todo list -->
<form hx-post="/todos" hx-target="#todo-list" hx-swap="outerHTML">
```

### 3. Individual Item Updates
```html
<!-- Toggle button updates only the specific todo item -->
<button hx-put="/todos/{id}/toggle" hx-target="#todo-{id}">
```

### 4. Confirmation Dialogs
```html
<!-- Delete with confirmation -->
<button hx-delete="/todos/{id}" hx-confirm="Are you sure?">
```

### 5. Auto-refresh
```javascript
// Auto-refresh notifications every 5 seconds
setInterval(() => {
    htmx.ajax('GET', '/notifications', {target: '#notifications'});
}, 5000);
```

## 🎨 UI/UX Features

- **Responsive Design**: Mobile-first approach with Tailwind CSS
- **Loading Indicators**: HTMX-powered loading states
- **Smooth Animations**: CSS transitions and custom animations
- **Visual Feedback**: Color-coded states and hover effects
- **Accessibility**: Semantic HTML and keyboard navigation

## 📁 Project Structure

```
src/main/
├── java/org/acme/
│   └── GreetingResource.java    # Main controller with HTMX endpoints
└── resources/
    └── templates/
        ├── index.html          # Main page template
        ├── searchResults.html  # Search fragment
        ├── todoList.html       # Todo list fragment
        ├── todoItem.html       # Individual todo fragment
        └── notification.html   # Notifications fragment
```

## 🔧 Key Endpoints

- `GET /` - Main page (server-side rendered)
- `POST /search` - Live search (HTMX fragment)
- `POST /todos` - Add todo (HTMX fragment)
- `PUT /todos/{id}/toggle` - Toggle todo (HTMX fragment)
- `DELETE /todos/{id}` - Delete todo (HTMX fragment)
- `GET /notifications` - Get notifications (HTMX fragment)
- `DELETE /notifications` - Clear notifications (HTMX fragment)

## 🌟 Why This Approach?

1. **Performance**: Initial server-side rendering + targeted updates
2. **Simplicity**: No complex JavaScript frameworks
3. **SEO Friendly**: Full HTML on initial load
4. **Progressive Enhancement**: Works without JavaScript
5. **Developer Experience**: Server-side logic with modern UI
6. **Maintainability**: Clear separation of concerns

This demo showcases how HTMX enables building modern, interactive web applications while maintaining the simplicity and power of server-side rendering.