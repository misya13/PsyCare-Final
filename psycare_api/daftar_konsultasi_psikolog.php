<?php
header("Content-Type: application/json");
require_once "koneksi.php";

$psychologist_id = isset($_GET["psychologist_id"])
    ? intval($_GET["psychologist_id"])
    : 0;

if ($psychologist_id <= 0) {
    echo json_encode([
        "success" => false,
        "message" => "ID psikolog tidak valid"
    ]);
    exit;
}

$stmt = $conn->prepare("
    SELECT
        c.id,
        c.jenis,
        c.jadwal,
        c.keluhan,
        c.status,
        u.nama AS nama_pasien,
        u.email AS email_pasien
    FROM consultations c
    INNER JOIN users u ON c.user_id = u.id
    WHERE c.psychologist_id = ?
    ORDER BY c.id DESC
");

$stmt->bind_param("i", $psychologist_id);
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