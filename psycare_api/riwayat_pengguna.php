<?php
header("Content-Type: application/json");
require_once "koneksi.php";

$user_id = $_GET["user_id"] ?? 0;

if (!$user_id) {
    echo json_encode([
        "success" => false,
        "message" => "User ID wajib diisi"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "SELECT c.id, p.nama AS nama_psikolog,
    c.jenis, c.jadwal, c.keluhan, c.status
    FROM consultations c
    LEFT JOIN psychologists p ON c.psychologist_id = p.id
    WHERE c.user_id = ?
    ORDER BY c.created_at DESC"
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