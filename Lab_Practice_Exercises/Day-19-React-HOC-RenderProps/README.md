# Day 19 — Higher Order Components and Render Props

## Exercises Covered
- **Exercise 1**: Created `src/hoc/withLogger.jsx` Higher Order Component.
- **Exercise 2**: Wrapped `StudentList` and `CourseList` with `withLogger`.
- **Exercise 3**: Implemented `StudentFilterProvider.jsx` using the Render Props pattern.
- **Exercise 4**: Comparison table below.

## Comparison: Normal Components vs. HOC vs. Render Props
| Feature | Normal Component | Higher Order Component (HOC) | Render Props |
| --- | --- | --- | --- |
| **Purpose** | Render UI directly | Reuse logic by wrapping a component | Reuse logic by passing a render function |
| **Syntax** | `<StudentList />` | `withLogger(StudentList)` | `<Provider render={(data) => ...} />` |
| **Data Flow** | Via props | Injected props from wrapper | Arguments passed to `render` callback |
| **Risk** | Limited logic reuse | Wrapper hell / prop name collisions | Nested callback indentation |
| **Modern Alternative** | Functional components | Custom Hooks (`useLogger`) | Custom Hooks (`useFilter`) |

## How to Run
```powershell
cd student-react-app
npm run dev
```
