<?php
header("Content-Type: application/json");
require_once "koneksi.php";

$data = json_decode(file_get_contents("php://input"), true);

$consultation_id = $data["consultation_id"] ?? 0;
$pesan = trim($data["pesan"] ?? "");

// Akun psikolog Dr. Andini
$sender_id = 2;

if ($consultation_id <= 0 || $pesan === "") {
    echo json_encode([
        "success" => false,
        "message" => "Data balasan belum lengkap"
    ]);
    exit;
}

// Pastikan akun pengirim adalah psikolog
$cek = $conn->prepare(
    "SELECT id FROM users WHERE id = ? AND role = 'psikolog'"
);
$cek->bind_param("i", $sender_id);
$cek->execute();
$hasil = $cek->get_result();

if ($hasil->num_rows === 0) {
    echo json_encode([
        "success" => false,
        "message" => "Akun psikolog tidak ditemukan"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO chat_messages
    (consultation_id, sender_id, pesan)
    VALUES (?, ?, ?)"
);

$stmt->bind_param("iis", $consultation_id, $sender_id, $pesan);

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Balasan psikolog berhasil disimpan",
        "id" => $stmt->insert_id
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Gagal menyimpan balasan"
    ]);
}

$stmt->close();
$cek->close();
$conn->close();
?>