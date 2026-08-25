# BÀI 3: TÍCH HỢP LOG TRACING TẬP TRUNG SLF4J MDC VỚI OPENTELEMETRY TRACEID

## 📌 1. Định Dạng Cấu Hình LogPattern Trong `logback-spring.xml`

```xml
<encoder>
    <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} [traceId=%X{traceId:-N/A}] - %msg%n</pattern>
</encoder>
```

### Giải thích:
- `%X{traceId:-N/A}`: Trích xuất giá trị key `traceId` được lưu trong SLF4J MDC. Nếu chưa có request (ngoài HTTP thread), mặc định hiển thị `-N/A`.

---

## 📌 2. Cơ Chế Chống Rò Rỉ Dữ Liệu Trong ThreadPool (MDC Isolation)

In Spring Boot, các luồng Tomcat HTTP Request Thread được tái sử dụng qua ThreadPool.
- Nếu không dọn dẹp MDC trong khối `finally` của Filter:
  ```java
  try {
      MDC.put("traceId", traceId);
      chain.doFilter(request, response);
  } finally {
      MDC.remove("traceId"); // CRITICAL CLEANUP
  }
  ```
- **Rủi ro rò rỉ (Thread Poisoning)**: Một request mới của Khách hàng B xử lý trên luồng vừa dùng xong của Khách hàng A sẽ kế thừa lầm `traceId` của Khách hàng A ➔ Gây hỗn loạn log điều tra sự cố ngân hàng.
