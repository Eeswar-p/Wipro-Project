# Day 14 — Introduction to React and Project Setup

## Exercises Covered
- **Exercise 1**: Verified Node.js (`v23.5.0`) and npm (`11.10.1`).
- **Exercise 2**: Created `student-react-app` using Vite (`create-vite` React template).
- **Exercise 3**: Project structure overview:
  - `package.json`: Project metadata, scripts (`dev`, `build`, `preview`), and dependencies.
  - `src/`: Application source code (components, styles, entry point).
  - `public/`: Static assets served as-is from the root path.
  - `src/App.jsx`: Root React component composing the UI.
  - `src/main.jsx`: Entry point that mounts `<App />` into `#root` in `index.html`.
- **Exercise 4**: Created `src/components/Welcome.jsx` displaying student information inside `App.jsx`.

## How to Run
```powershell
cd student-react-app
npm install
npm run dev
```
Open `http://localhost:5173`.
