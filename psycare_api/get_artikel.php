<?php
header("Content-Type: application/json");
require_once "koneksi.php";

$query = "SELECT id, judul, isi, tanggal
          FROM articles
          ORDER BY tanggal DESC";

$result = $conn->query($query);

if ($result) {
    $data = [];

    while ($row = $result->fetch_assoc()) {
        $data[] = $row;
    }

    echo json_encode([
        "success" => true,
        "data" => $data
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil artikel"
    ]);
}

$conn->close();
?>