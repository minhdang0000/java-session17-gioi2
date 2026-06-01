import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        OrderManager manager = new OrderManager();
        Scanner scanner = new Scanner(System.in);

        while (true) {
            try {
                System.out.println("\n--- QUẢN LÝ ĐƠN HÀNG ---");
                System.out.println("1. Thêm sản phẩm mới");
                System.out.println("2. Cập nhật thông tin khách hàng");
                System.out.println("3. Tạo đơn hàng mới");
                System.out.println("4. Hiển thị danh sách đơn hàng");
                System.out.println("5. Tìm kiếm theo khách hàng");
                System.out.println("6. Thêm khách hàng mới");
                System.out.println("7. Thoát");
                System.out.print("Chọn chức năng: ");

                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1:
                        System.out.print("Nhập tên sản phẩm: ");
                        String pName = scanner.nextLine();
                        if (pName.trim().isEmpty()) {
                            System.out.println("Lỗi: Tên không được để trống!");
                            break;
                        }
                        System.out.print("Nhập giá sản phẩm: ");
                        double pPrice = Double.parseDouble(scanner.nextLine());
                        manager.addProduct(new Product(pName, pPrice));
                        break;

                    case 2:
                        System.out.print("Nhập ID khách hàng cần cập nhật: ");
                        int cId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Nhập tên mới: ");
                        String newName = scanner.nextLine();
                        System.out.print("Nhập email mới: ");
                        String newEmail = scanner.nextLine();
                        if (newName.trim().isEmpty() || newEmail.trim().isEmpty()) {
                            System.out.println("Lỗi: Thông tin không được để trống!");
                            break;
                        }
                        manager.updateCustomer(cId, new Customer(newName, newEmail));
                        break;

                    case 3:
                        System.out.print("Nhập ID khách hàng: ");
                        int orderCId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Nhập ID sản phẩm: ");
                        int orderPId = Integer.parseInt(scanner.nextLine());
                        System.out.print("Nhập số lượng: ");
                        int quantity = Integer.parseInt(scanner.nextLine());

                        Product product = manager.getProductById(orderPId);
                        if (product == null) {
                            System.out.println("Lỗi: Sản phẩm không tồn tại!");
                            break;
                        }

                        double totalAmount = product.getPrice() * quantity;
                        Order order = new Order(orderCId, LocalDate.now(), totalAmount);
                        manager.createOrder(order);
                        break;

                    case 4:
                        manager.listAllOrders();
                        break;

                    case 5:
                        System.out.print("Nhập ID khách hàng: ");
                        int searchCId = Integer.parseInt(scanner.nextLine());
                        List<Order> orders = manager.getOrdersByCustomer(searchCId);
                        if (orders.isEmpty()) {
                            System.out.println("Không tìm thấy đơn hàng nào.");
                        } else {
                            for (Order o : orders) {
                                System.out.println("ID Đơn: " + o.getId() + " | Ngày: " + o.getOrderDate() + " | Tổng tiền: " + o.getTotalAmount());
                            }
                        }
                        break;

                    case 6:
                        System.out.print("Nhập tên khách hàng: ");
                        String custName = scanner.nextLine();
                        System.out.print("Nhập email khách hàng: ");
                        String custEmail = scanner.nextLine();
                        if (custName.trim().isEmpty() || custEmail.trim().isEmpty()) {
                            System.out.println("Lỗi: Thông tin không được để trống!");
                            break;
                        }
                        manager.addCustomer(new Customer(custName, custEmail));
                        break;

                    case 7:
                        System.out.println("Đã thoát chương trình!");
                        return;

                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Lỗi nhập liệu: Vui lòng nhập đúng định dạng số!");
            } catch (Exception e) {
                System.out.println("Có lỗi xảy ra: " + e.getMessage());
            }
        }
    }
}