//This is to show about factory method
import 'package:flutter/material.dart';

enum EmployeeType { programmer, hr, officer }

abstract class Employee {
  void work();

  factory Employee(EmployeeType type) {
    switch (type) {
      case EmployeeType.programmer:
        return Programmer();
      case EmployeeType.hr:
        return HRManager();
      case EmployeeType.officer:
        return Officer();
    }
  }

}





class Programmer implements Employee {
  @override
  void work() {
    debugPrint('coding an app');
  }
}

class HRManager implements Employee {
  @override
  void work() {
    debugPrint('recruiting people');
  }
}

class Officer implements Employee {
  @override
  void work() {
    debugPrint('checking in');
  }
}

class FactoryMethod {
  static Employee getEmployee(String type) {
    switch (type) {
      case 'programmer':
        return Programmer();
      case 'hr':
        return HRManager();
      case 'officer':
        return Officer();
      default:
        return Programmer();
    }
  }
}
