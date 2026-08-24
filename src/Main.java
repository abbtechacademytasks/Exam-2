void main() {
    EmployeeHandler handler = new EmployeeHandler();
    try {
        handler.run();
    } catch (Exception e) {
        e.printStackTrace();
    }
}
