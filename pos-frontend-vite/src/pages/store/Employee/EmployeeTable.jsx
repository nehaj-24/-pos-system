
import React from "react";
import {
  Table,
  TableHeader,
  TableRow,
  TableHead,
  TableBody,
  TableCell,
} from "@/components/ui/table";
import { Button } from "@/components/ui/button";
import { Edit, Trash2, Mail, Phone, MapPin } from "lucide-react";
import { toast } from "sonner";

const EmployeeTable = ({ employees, onEdit, onDelete }) => {
  // Handle different API response formats.
  const employeeList = Array.isArray(employees)
    ? employees
    : Array.isArray(employees?.employees)
      ? employees.employees
      : Array.isArray(employees?.content)
        ? employees.content
        : Array.isArray(employees?.data)
          ? employees.data
          : Array.isArray(employees?.data?.employees)
            ? employees.data.employees
            : [];

  if (employeeList.length === 0) {
    return (
      <div className="text-center py-8 text-gray-500">
        No employees found.
      </div>
    );
  }

  return (
    <div className="overflow-x-auto">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead>Name</TableHead>
            <TableHead>Contact</TableHead>
            <TableHead>Role</TableHead>
            <TableHead>Branch</TableHead>
            <TableHead className="text-right">Actions</TableHead>
          </TableRow>
        </TableHeader>

        <TableBody>
          {employeeList.map((employee, index) => (
            <TableRow key={employee.id ?? index}>
              <TableCell className="font-medium">
                {employee.fullName || employee.name || "N/A"}
              </TableCell>

              <TableCell>
                <div className="flex items-center space-x-2">
                  <Mail className="h-4 w-4 text-gray-500" />
                  <span>{employee.email || "N/A"}</span>
                </div>

                <div className="flex items-center space-x-2">
                  <Phone className="h-4 w-4 text-gray-500" />
                  <span>{employee.phone || "N/A"}</span>
                </div>
              </TableCell>

              <TableCell>
                {employee.role?.replace("ROLE_", "") || "N/A"}
              </TableCell>

              <TableCell>
                <div className="flex items-center space-x-2">
                  <MapPin className="h-4 w-4 text-gray-500" />
                  <span>
                    {employee.branch?.name || employee.branchName || "N/A"}
                  </span>
                </div>
              </TableCell>

              <TableCell className="text-right">
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => onEdit?.(employee)}
                >
                  <Edit className="h-4 w-4" />
                </Button>

                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => {
                    onDelete?.(employee.id);
                  }}
                  className="text-red-600 hover:text-red-800"
                >
                  <Trash2 className="h-4 w-4" />
                </Button>
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
};

export default EmployeeTable;
