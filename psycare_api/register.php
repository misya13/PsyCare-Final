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

// Membaca data JSON dari Android
$data = json_decode(file_get_contents("php://input"), true);

// Mendukung JSON dan form POST
$nama = trim($data["nama"] ?? $_POST["nama"] ?? "");
$email = trim($data["email"] ?? $_POST["email"] ?? "");
$password = $data["password"] ?? $_POST["password"] ?? "";

if ($nama === "" || $email === "" || $password === "") {
    echo json_encode([
        "success" => false,
        "message" => "Semua kolom wajib diisi"
    ]);
    exit;
}

if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    echo json_encode([
        "success" => false,
        "message" => "Format email tidak valid"
    ]);
    exit;
}

if (strlen($password) < 8) {
    echo json_encode([
        "success" => false,
        "message" => "Password minimal 8 karakter"
    ]);
    exit;
}

// Periksa email
$cek = $conn->prepare(
    "SELECT id FROM users WHERE email = ?"
);
$cek->bind_param("s", $email);
$cek->execute();
$cek->store_result();

if ($cek->num_rows > 0) {
    echo json_encode([
        "success" => false,
        "message" => "Email sudah terdaftar"
    ]);
    $cek->close();
    $conn->close();
    exit;
}
$cek->close();

// Enkripsi password
$password_hash = password_hash($password, PASSWORD_DEFAULT);

// Simpan akun dengan role default pasien
$stmt = $conn->prepare(
    "INSERT INTO users (nama, email, password)
     VALUES (?, ?, ?)"
);

$stmt->bind_param("sss", $nama, $email, $password_hash);

if ($stmt->execute()) {
    echo json_encode([
        "success" => true,
        "message" => "Registrasi PsyCare berhasil",
        "user_id" => $stmt->insert_id
    ]);
} else {
    http_response_code(500);
    echo json_encode([
        "success" => false,
        "message" => "Registrasi gagal"
    ]);
}

$stmt->close();
$conn->close();
?>