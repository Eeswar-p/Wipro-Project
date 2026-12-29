# Day 21 — Routing Transitions and Node.js

## Exercises Covered
- **Exercises 1–3 (React Nested & Dynamic Routing)**:
  - Nested layout route: `/students` with `<Outlet />`
  - Dynamic student detail route: `/students/:id` using `useParams()`
  - Programmatic navigation with `useNavigate()`
- **Exercises 4 & 6 (Node.js HTTP Server)**: `node-server/server.js` using built-in `node:http` serving student records in JSON (`GET /students`, `GET /students/:id`).
- **Exercise 5 (Node.js Core Concepts)**:
  - **Node modules**: Reusable JS files imported via `require()` (CommonJS) or `import` (ESM).
  - **npm**: Package manager for installing dependencies and running scripts.
  - **Buffers**: Fixed-size binary data containers for raw bytes.
  - **Streams**: Process data chunk-by-chunk (Readable, Writable, Duplex, Transform) without loading everything into memory.
  - **File System (`fs`)**: Built-in module for reading, writing, and managing files.

## How to Run
```powershell
# React app
cd student-react-app; npm run dev

# Node.js JSON server
node node-server/server.js
```
