<?php
header("Content-Type: application/json");
require_once "koneksi.php";

if ($_SERVER["REQUEST_METHOD"] !== "GET") {
    http_response_code(405);
    echo json_encode([
        "success" => false,
        "message" => "Gunakan metode GET"
    ]);
    exit;
}

$user_id = intval($_GET["user_id"] ?? 0);

if ($user_id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "User ID tidak valid"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "SELECT id, user_id, psychologist_id, jenis, jadwal, keluhan, status
     FROM consultations
     WHERE user_id = ?
     ORDER BY id DESC"
);

$stmt->bind_param("i", $user_id);
$stmt->execute();

$result = $stmt->get_result();
$data = [];

while ($row = $result->fetch_assoc()) {
    $data[] = $row;
}

echo json_encode([
    "success" => true,
    "data" => $data
]);

$stmt->close();
$conn->close();
?>