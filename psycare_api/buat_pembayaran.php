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

$consultation_id = $data["consultation_id"] ?? 0;
$metode = $data["metode"] ?? "";
$jumlah = $data["jumlah"] ?? 0;

$metode_valid = [
    "QRIS",
    "Transfer Bank",
    "E-Wallet",
    "Bayar di Tempat"
];

if (
    !$consultation_id ||
    !in_array($metode, $metode_valid) ||
    $jumlah <= 0
) {
    echo json_encode([
        "success" => false,
        "message" => "Data pembayaran belum lengkap"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO payments
    (consultation_id, metode, jumlah, status)
    VALUES (?, ?, ?, 'menunggu')"
);

$stmt->bind_param(
    "isd",
    $consultation_id,
    $metode,
    $jumlah
);

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Pembayaran berhasil dibuat",
        "payment_id" => $stmt->insert_id,
        "status" => "menunggu"
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Gagal membuat pembayaran"
    ]);
}

$stmt->close();
$conn->close();
?>