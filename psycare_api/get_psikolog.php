<?php
header("Content-Type: application/json");

require_once "koneksi.php";

$query = "SELECT id, nama, spesialisasi, pendidikan,
          pengalaman, foto, lokasi_praktik, tarif
          FROM psychologists";

$result = $conn->query($query);

if ($result) {
    $psikolog = [];

    while ($row = $result->fetch_assoc()) {
        $psikolog[] = $row;
    }

    echo json_encode([
        "success" => true,
        "data" => $psikolog
    ]);
} else {
    echo json_encode([
        "success" => false,
        "message" => "Gagal mengambil data psikolog"
    ]);
}

$conn->close();
?>