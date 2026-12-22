<?php
header("Content-Type: application/json");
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

$user_id = $data["user_id"] ?? 0;
$psychologist_id = $data["psychologist_id"] ?? 0;
$jenis = $data["jenis"] ?? "";
$jadwal = $data["jadwal"] ?? null;
$keluhan = trim($data["keluhan"] ?? "");

if (!$user_id || !$psychologist_id || !in_array($jenis, ["online", "offline"]) || !$jadwal || $keluhan === "") {
    echo json_encode([
        "success" => false,
        "message" => "Data konsultasi belum lengkap"
    ]);
    exit;
}

$stmt = $conn->prepare(
    "INSERT INTO consultations
    (user_id, psychologist_id, jenis, jadwal, keluhan)
    VALUES (?, ?, ?, ?, ?)"
);

$stmt->bind_param(
    "iisss",
    $user_id,
    $psychologist_id,
    $jenis,
    $jadwal,
    $keluhan
);

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Permintaan konsultasi berhasil disimpan",
        "id" => $stmt->insert_id
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Gagal menyimpan konsultasi"
    ]);
}

$stmt->close();
$conn->close();
?>