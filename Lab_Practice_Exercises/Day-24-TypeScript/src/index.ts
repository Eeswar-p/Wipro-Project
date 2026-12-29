// Exercise 2: Variables, data types, arrays, functions, loops, conditions
const courseTitle: string = "Wipro TalentNext Full-Stack";
const totalDays: number = 33;
const isActive: boolean = true;
const departments: string[] = ["CSE", "ECE", "IT", "MECH"];

function getGrade(marks: number): string {
  if (marks >= 90) return "A+";
  if (marks >= 75) return "A";
  if (marks >= 60) return "B";
  if (marks >= 40) return "C";
  return "F";
}

console.log(`Course: ${courseTitle} | Days: ${totalDays} | Active: ${isActive}`);
console.log("Departments:", departments.join(", "));

// Exercise 5: Interface
export interface IStudent {
  studentId: number;
  studentName: string;
  department: string;
  email: string;
  marks: number;
}

// Exercise 3: Student Class
export class Student implements IStudent {
  constructor(
    public studentId: number,
    public studentName: string,
    public department: string,
    public email: string,
    public marks: number
  ) {}

  getStatus(): string {
    return this.marks >= 40 ? "Pass" : "Fail";
  }

  displayDetails(): string {
    return `#${this.studentId} ${this.studentName} (${this.department}) - ${this.marks}% [${getGrade(this.marks)} / ${this.getStatus()}]`;
  }
}

// Exercise 4: Inheritance
export class GraduateStudent extends Student {
  constructor(
    studentId: number,
    studentName: string,
    department: string,
    email: string,
    marks: number,
    public thesisTopic: string
  ) {
    super(studentId, studentName, department, email, marks);
  }

  override displayDetails(): string {
    return `${super.displayDetails()} | Thesis: ${this.thesisTopic}`;
  }
}

// Exercise 6: Array of Student objects and display details
const students: Student[] = [
  new Student(101, "Aarav Sharma", "CSE", "aarav@example.com", 88.5),
  new Student(102, "Priya Nair", "ECE", "priya@example.com", 93.0),
  new Student(103, "Rohan Verma", "IT", "rohan@example.com", 72.0),
  new GraduateStudent(201, "Sneha Iyer", "CSE", "sneha@example.com", 95.5, "Distributed Microservices"),
];

console.log("\n=== Student Records ===");
for (const student of students) {
  console.log(student.displayDetails());
}
