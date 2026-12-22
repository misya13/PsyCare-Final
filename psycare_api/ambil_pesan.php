<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");

require_once "koneksi.php";

$consultation_id = $_GET["consultation_id"] ?? 0;

if ($consultation_id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "ID konsultasi tidak valid"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "SELECT 
        chat_messages.id,
        chat_messages.consultation_id,
        chat_messages.sender_id,
        users.nama AS nama_pengirim,
        users.role AS role_pengirim,
        chat_messages.pesan,
        chat_messages.waktu
    FROM chat_messages
    JOIN users ON chat_messages.sender_id = users.id
    WHERE chat_messages.consultation_id = ?
    ORDER BY chat_messages.waktu ASC"
);

$stmt->bind_param("i", $consultation_id);
$stmt->execute();

$result = $stmt->get_result();
$pesan = [];

while ($row = $result->fetch_assoc()) {
    $pesan[] = $row;
}

echo json_encode([
    "success" => true,
    "data" => $pesan
]);

$stmt->close();
$conn->close();
?>