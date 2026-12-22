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
    "SELECT id, mood, catatan, tanggal
     FROM mood_records
     WHERE user_id = ?
     ORDER BY tanggal DESC"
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