<?php
header("Content-Type: application/json");
require_once "koneksi.php";

$data = json_decode(file_get_contents("php://input"), true);

$consultation_id = intval($data["consultation_id"] ?? 0);
$sender_id = intval($data["sender_id"] ?? 0);
$pesan = trim($data["pesan"] ?? "");

if ($consultation_id <= 0 || $sender_id <= 0 || $pesan === "") {
    echo json_encode([
        "success" => false,
        "message" => "Data pesan belum lengkap"
    ]);
    exit;
}

// Ambil data konsultasi dan akun psikolog
$cek = $conn->prepare("
    SELECT
        c.id,
        c.user_id AS pasien_id,
        p.user_id AS psikolog_user_id
    FROM consultations c
    LEFT JOIN psychologists p
        ON p.id = c.psychologist_id
    WHERE c.id = ?
");

$cek->bind_param("i", $consultation_id);
$cek->execute();
$konsultasi = $cek->get_result()->fetch_assoc();
$cek->close();

if (!$konsultasi) {
    echo json_encode([
        "success" => false,
        "message" => "Data konsultasi tidak ditemukan"
    ]);
    exit;
}

$pasien_id = intval($konsultasi["pasien_id"]);
$psikolog_user_id = intval($konsultasi["psikolog_user_id"]);

// Pastikan pengirim adalah pasien atau psikolog konsultasi tersebut
if ($sender_id != $pasien_id && $sender_id != $psikolog_user_id) {
    echo json_encode([
        "success" => false,
        "message" => "Akun tidak memiliki akses ke konsultasi ini"
    ]);
    exit;
}

// Simpan pesan
$stmt = $conn->prepare("
    INSERT INTO chat_messages
    (consultation_id, sender_id, pesan)
    VALUES (?, ?, ?)
");

$stmt->bind_param("iis", $consultation_id, $sender_id, $pesan);

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Pesan berhasil dikirim",
        "id" => $stmt->insert_id
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Gagal menyimpan pesan"
    ]);
}

$stmt->close();
$conn->close();
?>