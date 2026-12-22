<?php
header("Content-Type: application/json");
require_once "koneksi.php";

$data = json_decode(file_get_contents("php://input"), true);

$user_id = $data["user_id"] ?? 0;
$mood = trim($data["mood"] ?? "");
$catatan = trim($data["catatan"] ?? "");

if (!$user_id || $mood === "") {
    echo json_encode([
        "success" => false,
        "message" => "User ID dan mood wajib diisi"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO mood_records (user_id, mood, catatan)
     VALUES (?, ?, ?)"
);

$stmt->bind_param("iss", $user_id, $mood, $catatan);

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Catatan suasana hati berhasil disimpan"
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Gagal menyimpan catatan"
    ]);
}

$stmt->close();
$conn->close();
?>