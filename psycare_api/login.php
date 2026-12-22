<?php
header("Content-Type: application/json");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

require_once "koneksi.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    http_response_code(405);
    echo json_encode([
        "status" => false,
        "pesan" => "Gunakan metode POST"
    ]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);

$email = trim($data["email"] ?? "");
$password = $data["password"] ?? "";

if ($email === "" || $password === "") {
    echo json_encode([
        "status" => false,
        "pesan" => "Email dan password wajib diisi"
    ]);
    exit;
}

// Ambil data akun dan profil psikolog jika tersedia
$query = $conn->prepare(
    "SELECT
        u.id,
        u.nama,
        u.email,
        u.password,
        u.role,
        p.id AS psychologist_id
     FROM users u
     LEFT JOIN psychologists p ON p.user_id = u.id
     WHERE u.email = ?"
);

$query->bind_param("s", $email);
$query->execute();

$result = $query->get_result();

if ($result->num_rows > 0) {
    $user = $result->fetch_assoc();

    if (password_verify($password, $user["password"])) {
        echo json_encode([
            "status" => true,
            "pesan" => "Login berhasil",
            "data" => [
                "id" => (int)$user["id"],
                "nama" => $user["nama"],
                "email" => $user["email"],
                "role" => $user["role"],
                "psychologist_id" => $user["psychologist_id"] !== null
                    ? (int)$user["psychologist_id"]
                    : null
            ]
        ]);
    } else {
        echo json_encode([
            "status" => false,
            "pesan" => "Password salah"
        ]);
    }
} else {
    echo json_encode([
        "status" => false,
        "pesan" => "Email belum terdaftar"
    ]);
}

$query->close();
$conn->close();
?>