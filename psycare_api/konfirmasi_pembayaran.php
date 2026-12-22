<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

require_once "koneksi.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Gunakan metode POST"
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);

$payment_id = $data["payment_id"] ?? 0;

if (!$payment_id) {
    echo json_encode([
        "success" => false,
        "message" => "ID pembayaran tidak ditemukan"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "UPDATE payments
     SET status = 'berhasil'
     WHERE id = ? AND status = 'menunggu'"
);

$stmt->bind_param("i", $payment_id);
$stmt->execute();

if ($stmt->affected_rows > 0) {
    echo json_encode([
        "success" => true,
        "message" => "Pembayaran berhasil dikonfirmasi"
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Pembayaran tidak ditemukan atau sudah diproses"
    ]);
}

$stmt->close();
$conn->close();
?>