package com.wipro.talentnext.student.department;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class DepartmentService {
    private final Map<Long, Department> store = new ConcurrentHashMap<>();
    private final AtomicLong idGen = new AtomicLong(1);

    public DepartmentService() {
        save(new Department(null, "CSE"));
        save(new Department(null, "ECE"));
    }

    public List<Department> findAll() {
        return new ArrayList<>(store.values());
    }

    public Department findById(Long id) {
        return store.get(id);
    }

    public Department save(Department dept) {
        Long id = dept.getDepartmentId() != null ? dept.getDepartmentId() : idGen.getAndIncrement();
        dept.setDepartmentId(id);
        store.put(id, dept);
        return dept;
    }
}
