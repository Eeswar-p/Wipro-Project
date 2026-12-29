const http = require('node:http');

const PORT = 3001;

const students = [
  { studentId: 101, studentName: 'Aarav Sharma', department: 'CSE', email: 'aarav@example.com', marks: 88.5 },
  { studentId: 102, studentName: 'Priya Nair', department: 'ECE', email: 'priya@example.com', marks: 91.0 },
  { studentId: 103, studentName: 'Rohan Verma', department: 'IT', email: 'rohan@example.com', marks: 76.5 },
];

const server = http.createServer((req, res) => {
  res.setHeader('Content-Type', 'application/json');
  res.setHeader('Access-Control-Allow-Origin', '*');

  if (req.url === '/students' && req.method === 'GET') {
    res.writeHead(200);
    res.end(JSON.stringify(students));
    return;
  }

  const match = req.url?.match(/^\/students\/(\d+)$/);
  if (match && req.method === 'GET') {
    const student = students.find((s) => s.studentId === Number(match[1]));
    if (student) {
      res.writeHead(200);
      res.end(JSON.stringify(student));
    } else {
      res.writeHead(404);
      res.end(JSON.stringify({ error: 'Student not found' }));
    }
    return;
  }

  res.writeHead(200);
  res.end(JSON.stringify({ message: 'Node.js HTTP Student Server is running', endpoints: ['/students', '/students/:id'] }));
});

server.listen(PORT, () => {
  console.log(`Node.js student server running at http://localhost:${PORT}`);
});
