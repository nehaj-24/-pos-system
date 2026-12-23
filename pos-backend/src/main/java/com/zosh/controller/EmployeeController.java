
package com.zosh.controller;

import com.zosh.domain.UserRole;
import com.zosh.mapper.UserMapper;
import com.zosh.modal.User;
import com.zosh.payload.dto.UserDTO;
import com.zosh.service.EmployeeService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    // Create employee under a store
    @PostMapping("/store/{storeId}")
    @PreAuthorize("hasAnyRole('STORE_ADMIN', 'STORE_MANAGER')")
    public ResponseEntity<UserDTO> createStoreEmployee(
            @RequestBody UserDTO employee,
            @PathVariable Long storeId) throws Exception {

        UserDTO createdEmployee =
                employeeService.createStoreEmployee(employee, storeId);

        return new ResponseEntity<>(createdEmployee, HttpStatus.CREATED);
    }

    // Create employee under a branch
    @PostMapping("/branch/{branchId}")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER')")
    public ResponseEntity<UserDTO> createBranchEmployee(
            @RequestBody User employee,
            @PathVariable Long branchId) throws Exception {

        User createdEmployee =
                employeeService.createBranchEmployee(employee, branchId);

        return new ResponseEntity<>(UserMapper.toDTO(createdEmployee), HttpStatus.CREATED);
    }

    // Update employee
    @PutMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('STORE_ADMIN', 'STORE_MANAGER', 'BRANCH_MANAGER')")
    public ResponseEntity<UserDTO> updateEmployee(
            @PathVariable Long employeeId,
            @RequestBody User employeeDetails) throws Exception {

        User updatedEmployee =
                employeeService.updateEmployee(employeeId, employeeDetails);

        return new ResponseEntity<>(UserMapper.toDTO(updatedEmployee), HttpStatus.OK);
    }

    // Delete employee
    @DeleteMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('STORE_ADMIN')")
    public ResponseEntity<Void> deleteEmployee(
            @PathVariable Long employeeId) throws Exception {

        employeeService.deleteEmployee(employeeId);

        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // Find employee by ID
    @GetMapping("/{employeeId}")
    @PreAuthorize("hasAnyRole('STORE_ADMIN', 'STORE_MANAGER', 'BRANCH_MANAGER')")
    public ResponseEntity<UserDTO> findEmployeeById(
            @PathVariable Long employeeId) throws Exception {

        User employee =
                employeeService.findEmployeeById(employeeId);

        return new ResponseEntity<>(UserMapper.toDTO(employee), HttpStatus.OK);
    }

    // Get all employees belonging to a store
    @GetMapping("/store/{storeId}")
    @PreAuthorize("hasAnyRole('STORE_ADMIN', 'STORE_MANAGER')")
    public ResponseEntity<List<UserDTO>> findStoreEmployees(
            @PathVariable Long storeId,
            @RequestParam(required = false) UserRole role) throws Exception {

        List<User> employees =
                employeeService.findStoreEmployees(storeId, role);

        return new ResponseEntity<>(UserMapper.toDTOList(employees), HttpStatus.OK);
    }

    // Get employees belonging to a branch
    @GetMapping("/branch/{branchId}")
    @PreAuthorize("hasAnyRole('BRANCH_MANAGER')")
    public ResponseEntity<List<UserDTO>> findBranchEmployees(
            @PathVariable Long branchId,
            @RequestParam(required = false) UserRole role) throws Exception {

        List<User> employees =
                employeeService.findBranchEmployees(branchId, role);

        return new ResponseEntity<>(UserMapper.toDTOList(employees), HttpStatus.OK);
    }
}
