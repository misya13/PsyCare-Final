<?php
header("Content-Type: text/plain");
require_once "koneksi.php";

$nama = "Dr. Andini Putri";
$email = "psikolog@psycare.test";
$password = password_hash("Psikolog123!", PASSWORD_DEFAULT);
$role = "psikolog";

$cek = $conn->prepare("SELECT id FROM users WHERE email = ?");
$cek->bind_param("s", $email);
$cek->execute();
$cek->store_result();

if ($cek->num_rows > 0) {
    echo "Akun psikolog sudah tersedia.";
} else {
    $stmt = $conn->prepare(
        "INSERT INTO users (nama, email, password, role)
         VALUES (?, ?, ?, ?)"
    );
    $stmt->bind_param("ssss", $nama, $email, $password, $role);

    if ($stmt->execute()) {
        echo "Akun psikolog berhasil dibuat! ID: " . $stmt->insert_id;
    } else {
        echo "Gagal membuat akun psikolog.";
    }
    $stmt->close();
}

$cek->close();
$conn->close();
?>