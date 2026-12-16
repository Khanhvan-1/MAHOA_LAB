# BÁO CÁO BÀI THỰC HÀNH LAB 6

## 1. Thông tin sinh viên

- Họ và tên: Nguyễn Hưng Văn Khánh
- MSSV: 1150080021
- Lớp: 11 ĐH THMT

## 2. Nội dung

An toàn mạng và giám sát hệ thống theo LAB6_HuongDan.docx. Thư mục `LAB6_AnToanMang` dùng Python (`.venv`), Visual Studio Code và Npcap. Tất cả thao tác chỉ dùng `127.0.0.1` và mạng Wi-Fi riêng do mình quản lý.

- Bài 01 – Web Server 3 bậc: trả văn bản → phân nhánh `/`, `/admin`, `/missing` (200/404) → trả trang HTML `index.html`, `admin.html`. Có thực hành lỗi `IndentationError` và cách sửa.
- Bài 02 – ARP: hỏi MAC của gateway `192.168.1.1` bằng Scapy, đối chiếu với `arp -a`.
- Bài 03 – Bắt gói TCP trên loopback cổng 8080: quan sát bắt tay 3 bước S → SA → A, cổng tạm, cờ PA/FA.
- Bài 04 – Kiểm tra cổng 80, 443, 8080: OPEN khi server chạy, CLOSED (refused) sau khi dừng; UNKNOWN khi hết thời gian chờ.
- Bài 05 – ICMP: bắt cặp Echo Request/Reply (Type 8/0, cùng ID/Seq), lưu `icmp_original.pcap`; sửa payload thành `LAB6_MODIFIED` trên bản sao, tính lại `len` = 41 và hai checksum, chỉ ghi ra tệp, không phát lên mạng.
- Bài 06 – Giám sát: CPU, RAM, Disk, bộ đếm mạng, 5 tiến trình; ghi 3 mẫu vào `system_monitor.log`; gửi thật bản tin CPU/RAM qua bot Telegram (`get_chat_id.py`, `send_test.py`, `monitor-bot.py`: 1 tin thử + 3 Sample) và nhánh ngoại tuyến `monitor-bot-offline.py`.
- Mở rộng: giao diện Tkinter kiểm tra cổng `port_gui.py`; thêm Disk vào bản tin và gửi Telegram thật (`monitor-bot-disk.py`, bản ngoại tuyến `monitor-bot-disk-offline.py`); Tkinter hiển thị IP/MAC gateway (`gateway_gui.py`) và dòng TCP loopback (`tcp_gui.py`).

## 3. Chạy bằng Terminal

Trong VS Code chọn Terminal → New Terminal → PowerShell, tại thư mục `LAB6_AnToanMang`:

```powershell
python -m venv .venv
.\.venv\Scripts\python.exe -m pip install -r requirements.txt
.\.venv\Scripts\python.exe .\kiem_tra_moi_truong.py
```

Ví dụ chạy từng bài (Terminal A chạy server, Terminal B chạy công cụ):

```powershell
.\.venv\Scripts\python.exe .\webserver\webserver-html.py
.\.venv\Scripts\python.exe .\netcapture\network_capture.py
.\.venv\Scripts\python.exe .\portscanner\port_scanner.py
.\.venv\Scripts\python.exe .\icmp\icmp_listen.py
ping -n 3 127.0.0.1
.\.venv\Scripts\python.exe .\icmp\icmp_change.py
.\.venv\Scripts\python.exe .\monitor\monitor.py
.\.venv\Scripts\python.exe .\monitor\monitor-bot-offline.py
.\.venv\Scripts\python.exe .\mo_rong\port_gui.py
.\.venv\Scripts\python.exe .\mo_rong\gateway_gui.py
.\.venv\Scripts\python.exe .\mo_rong\tcp_gui.py
.\.venv\Scripts\python.exe .\monitor\monitor-bot-disk.py
.\.venv\Scripts\python.exe .\monitor\monitor-bot-disk-offline.py
```

Nếu cổng 8080 bận: `$env:LAB6_PORT = "18080"` trong mọi Terminal dùng cho Lab 6.

## 4. Ghi chú

Báo cáo đầy đủ kèm 65 hình minh chứng dạng vector SVG: `Lab16_Lop11THMT_1150080021_NguyenHungVanKhanh.docx`. Bài 06 đã gửi và nhận tin Telegram thật; token chỉ nhập ẩn, Chat ID được che trong hình. Không lưu token, Chat ID, tệp PCAP hay log vào kho. Gói ICMP đã sửa chỉ lưu thành tệp, không truyền lên mạng.
