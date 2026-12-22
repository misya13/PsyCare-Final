-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 22, 2026 at 09:11 AM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `psycare_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `articles`
--

CREATE TABLE `articles` (
  `id` int(11) NOT NULL,
  `judul` varchar(200) NOT NULL,
  `isi` text NOT NULL,
  `tanggal` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `articles`
--

INSERT INTO `articles` (`id`, `judul`, `isi`, `tanggal`) VALUES
(1, 'Mengenal Kesehatan Mental', 'Kesehatan mental merupakan kondisi kesejahteraan emosional, psikologis, dan sosial seseorang. Menjaga kesehatan mental dapat dilakukan dengan istirahat cukup, mengelola stres, dan bercerita kepada orang terpercaya.', '2026-11-28 06:04:38');

-- --------------------------------------------------------

--
-- Table structure for table `chat_messages`
--

CREATE TABLE `chat_messages` (
  `id` int(11) NOT NULL,
  `consultation_id` int(11) NOT NULL,
  `sender_id` int(11) NOT NULL,
  `pesan` text NOT NULL,
  `waktu` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `chat_messages`
--

INSERT INTO `chat_messages` (`id`, `consultation_id`, `sender_id`, `pesan`, `waktu`) VALUES
(1, 1, 1, 'halo,saya ingin berkonsultasi mengenai stres', '2026-11-30 08:38:46'),
(2, 1, 2, 'Halo,Saya Dr. Andini. Silahkan ceritakan apa yang sedang anda rasakan.', '2026-11-30 08:55:24'),
(3, 1, 1, 'dok,akhir2 ini saya sering merasa cemas dan sulit tidur', '2026-11-30 09:40:54'),
(4, 1, 2, 'Terima kasih sudah bercerita. Boleh ceritakan kapan biasanya perasaan cemas itu muncul?', '2026-11-30 09:40:54'),
(5, 1, 1, 'biasanya saat malam dok', '2026-11-30 09:41:11'),
(6, 1, 2, 'Terima kasih sudah berbagi cerita. Saya siap mendengarkan. Bisa ceritakan lebih lanjut mengenai hal tersebut?', '2026-11-30 09:41:11'),
(7, 2, 1, 'Saya sedang stres karena banyak tugas kuliah.', '2026-11-30 10:08:21'),
(8, 2, 2, 'Saya mengerti bahwa stres bisa terasa melelahkan. Apa hal yang akhir-akhir ini paling membebani pikiranmu?', '2026-11-30 10:08:21'),
(9, 2, 1, 'Saya sudah mencoba mengatur waktu belajar, tetapi terkadang masih merasa kewalahan.', '2026-11-30 10:09:09'),
(10, 2, 2, 'Terima kasih sudah berbagi cerita. Saya siap mendengarkan. Bisa ceritakan lebih lanjut mengenai hal tersebut?', '2026-11-30 10:09:09'),
(11, 2, 1, 'Saya merasa kewalahan karena tugas kuliah menumpuk dan saya takut tidak bisa menyelesaikannya tepat waktu.', '2026-11-30 10:10:59'),
(12, 2, 2, 'Terima kasih sudah bercerita. Boleh ceritakan kapan biasanya perasaan cemas itu muncul?', '2026-11-30 10:10:59'),
(13, 2, 1, 'Biasanya saat malam hari ketika saya sendirian dan memikirkan tugas kuliah.', '2026-11-30 10:12:45'),
(14, 2, 2, 'Terima kasih sudah berbagi cerita. Saya siap mendengarkan. Bisa ceritakan lebih lanjut mengenai hal tersebut?', '2026-11-30 10:12:45'),
(15, 2, 3, 'Halo Edmisya, terima kasih sudah mau bercerita. Saya memahami bahwa akhir-akhir ini kamu merasa kesulitan tidur karena terlalu banyak memikirkan masalah kuliah. Boleh ceritakan, apakah pikiran tersebut biasanya muncul saat akan tidur atau sepanjang hari?', '2026-12-02 12:24:10'),
(16, 2, 1, 'Terima kasih Dokter atas sarannya. Saya memang sering memikirkan tugas kuliah sampai sulit tidur. Saya ingin belajar bagaimana cara mengurangi rasa cemas dan mengatur pikiran agar lebih tenang.', '2026-12-02 12:26:19'),
(17, 3, 1, 'Saya akhir-akhir ini merasa cemas karena tugas kuliah yang menumpuk dan sering kesulitan tidur.', '2026-12-02 12:31:19'),
(18, 3, 3, 'Baik, terima kasih sudah bercerita dengan terbuka. Cobalah untuk mengatur waktu belajar dan istirahat secara seimbang. Saat pikiran mulai terasa penuh, luangkan waktu sejenak untuk menarik napas perlahan dan menenangkan diri. Jangan terlalu keras pada diri sendiri, ya. Kita bisa membahasnya lebih lanjut pada sesi konsultasi berikutnya.', '2026-12-02 12:33:34'),
(19, 8, 1, 'hari ini saya lagi betmut', '2026-12-04 06:49:15');

-- --------------------------------------------------------

--
-- Table structure for table `consultations`
--

CREATE TABLE `consultations` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `psychologist_id` int(11) DEFAULT NULL,
  `jenis` enum('online','offline') NOT NULL,
  `jadwal` datetime DEFAULT NULL,
  `keluhan` text DEFAULT NULL,
  `status` enum('menunggu','dikonfirmasi','selesai','dibatalkan') DEFAULT 'menunggu',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `consultations`
--

INSERT INTO `consultations` (`id`, `user_id`, `psychologist_id`, `jenis`, `jadwal`, `keluhan`, `status`, `created_at`) VALUES
(1, 1, 1, 'online', '2026-11-30 16:00:00', 'ingin konsultasi mengenai stres', 'menunggu', '2026-11-30 08:33:36'),
(2, 1, 1, 'online', '2026-11-30 17:06:39', 'Dok, saya akhir-akhir ini sulit tidur karena terlalu banyak memikirkan masalah kuliah.', 'menunggu', '2026-11-30 10:06:40'),
(3, 1, 1, 'online', '2026-12-02 19:31:02', 'Saya akhir-akhir ini merasa cemas karena tugas kuliah yang menumpuk dan sering kesulitan tidur.', 'menunggu', '2026-12-02 12:31:04'),
(4, 1, 1, 'offline', '2026-12-03 11:00:00', 'Pemesanan konsultasi tatap muka', 'menunggu', '2026-12-03 08:55:13'),
(5, 1, 1, 'online', '2026-12-03 17:33:49', 'hri ini saya sedang stres mkirin tugas', 'menunggu', '2026-12-03 10:33:49'),
(6, 1, 1, 'online', '2026-12-03 17:34:09', 'sy bt', 'menunggu', '2026-12-03 10:34:09'),
(7, 1, 1, 'online', '2026-12-03 18:04:51', 'hari ini saya lagi bete', 'menunggu', '2026-12-03 11:04:52'),
(8, 1, 1, 'online', '2026-12-04 13:48:46', 'hari', 'menunggu', '2026-12-04 06:48:48');

-- --------------------------------------------------------

--
-- Table structure for table `mental_tests`
--

CREATE TABLE `mental_tests` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `jawaban` text NOT NULL,
  `hasil` text DEFAULT NULL,
  `tanggal` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `mood_records`
--

CREATE TABLE `mood_records` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `mood` varchar(50) NOT NULL,
  `catatan` text DEFAULT NULL,
  `tanggal` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `mood_records`
--

INSERT INTO `mood_records` (`id`, `user_id`, `mood`, `catatan`, `tanggal`) VALUES
(1, 1, 'Senang', 'Hari ini saya merasa bahagia dan bersemangat.', '2026-11-30 07:01:17');

-- --------------------------------------------------------

--
-- Table structure for table `payments`
--

CREATE TABLE `payments` (
  `id` int(11) NOT NULL,
  `consultation_id` int(11) NOT NULL,
  `metode` enum('QRIS','Transfer Bank','E-Wallet','Bayar di Tempat') NOT NULL,
  `jumlah` decimal(10,2) NOT NULL,
  `status` enum('menunggu','berhasil','gagal') DEFAULT 'menunggu',
  `kode_pembayaran` varchar(100) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `payments`
--

INSERT INTO `payments` (`id`, `consultation_id`, `metode`, `jumlah`, `status`, `kode_pembayaran`, `created_at`) VALUES
(1, 5, 'QRIS', 75000.00, 'berhasil', NULL, '2026-12-03 10:33:55'),
(2, 7, 'QRIS', 75000.00, 'berhasil', NULL, '2026-12-03 11:06:11'),
(3, 8, 'QRIS', 75000.00, 'berhasil', NULL, '2026-12-04 06:49:01');

-- --------------------------------------------------------

--
-- Table structure for table `psychologists`
--

CREATE TABLE `psychologists` (
  `id` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `spesialisasi` varchar(100) DEFAULT NULL,
  `pendidikan` text DEFAULT NULL,
  `pengalaman` text DEFAULT NULL,
  `foto` varchar(255) DEFAULT NULL,
  `lokasi_praktik` text DEFAULT NULL,
  `tarif` decimal(12,2) DEFAULT 0.00,
  `user_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `psychologists`
--

INSERT INTO `psychologists` (`id`, `nama`, `spesialisasi`, `pendidikan`, `pengalaman`, `foto`, `lokasi_praktik`, `tarif`, `user_id`) VALUES
(1, 'Dr. Andini Putri', 'Psikolog Klinis', 'S2 Psikologis Profesi', '5 tahun', 'kosong', 'Bandar Lampung', 150.00, 3),
(2, 'Psikolog Bunga Lestari', 'Psikolog Remaja', 'S2 Psikologi', '3 tahun', 'kosong', 'Bandar Lampung', 100.00, NULL);

-- --------------------------------------------------------

--
-- Table structure for table `psychologist_schedules`
--

CREATE TABLE `psychologist_schedules` (
  `id` int(11) NOT NULL,
  `psychologist_id` int(11) NOT NULL,
  `tanggal` date NOT NULL,
  `jam_mulai` time NOT NULL,
  `jam_selesai` time NOT NULL,
  `status` enum('tersedia','dipesan') DEFAULT 'tersedia'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `nama` varchar(100) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` enum('pasien','admin','psikolog') DEFAULT 'pasien',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`id`, `nama`, `email`, `password`, `role`, `created_at`) VALUES
(1, 'edmisya', 'misya123@gmail.com', '$2y$10$2ShsNlL6/Zb.NQFNhCJUwutY4UAkWBwcBqYkfR7TGDPdc0A3.uPvS', 'pasien', '2026-11-28 05:14:30'),
(2, 'Dr. Andini Putri', 'psikolog@psycare.test', '$2y$10$7NUVHRVw5amL2Eh4/ML2M.Lr6kegWaVLb/QmbvDd7Fdhx0uZch58i', 'psikolog', '2026-11-30 08:42:01'),
(3, 'Dr.Andini Putri', 'dokter@psycare.com', '$2y$10$umT2VIqCF9Ic6g2T/x0Akej9ccEXL.8MdxcUkIT9OH6iOt8v2Qy6O', 'psikolog', '2026-12-02 11:35:31');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `articles`
--
ALTER TABLE `articles`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `chat_messages`
--
ALTER TABLE `chat_messages`
  ADD PRIMARY KEY (`id`),
  ADD KEY `consultation_id` (`consultation_id`),
  ADD KEY `sender_id` (`sender_id`);

--
-- Indexes for table `consultations`
--
ALTER TABLE `consultations`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `psychologist_id` (`psychologist_id`);

--
-- Indexes for table `mental_tests`
--
ALTER TABLE `mental_tests`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `mood_records`
--
ALTER TABLE `mood_records`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `payments`
--
ALTER TABLE `payments`
  ADD PRIMARY KEY (`id`);

--
-- Indexes for table `psychologists`
--
ALTER TABLE `psychologists`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `user_id` (`user_id`);

--
-- Indexes for table `psychologist_schedules`
--
ALTER TABLE `psychologist_schedules`
  ADD PRIMARY KEY (`id`),
  ADD KEY `psychologist_id` (`psychologist_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `articles`
--
ALTER TABLE `articles`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `chat_messages`
--
ALTER TABLE `chat_messages`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=20;

--
-- AUTO_INCREMENT for table `consultations`
--
ALTER TABLE `consultations`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `mental_tests`
--
ALTER TABLE `mental_tests`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `mood_records`
--
ALTER TABLE `mood_records`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `payments`
--
ALTER TABLE `payments`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `psychologists`
--
ALTER TABLE `psychologists`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT for table `psychologist_schedules`
--
ALTER TABLE `psychologist_schedules`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `chat_messages`
--
ALTER TABLE `chat_messages`
  ADD CONSTRAINT `chat_messages_ibfk_1` FOREIGN KEY (`consultation_id`) REFERENCES `consultations` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `chat_messages_ibfk_2` FOREIGN KEY (`sender_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `consultations`
--
ALTER TABLE `consultations`
  ADD CONSTRAINT `consultations_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `consultations_ibfk_2` FOREIGN KEY (`psychologist_id`) REFERENCES `psychologists` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `mental_tests`
--
ALTER TABLE `mental_tests`
  ADD CONSTRAINT `mental_tests_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `mood_records`
--
ALTER TABLE `mood_records`
  ADD CONSTRAINT `mood_records_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE CASCADE;

--
-- Constraints for table `psychologists`
--
ALTER TABLE `psychologists`
  ADD CONSTRAINT `fk_psychologists_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON DELETE SET NULL;

--
-- Constraints for table `psychologist_schedules`
--
ALTER TABLE `psychologist_schedules`
  ADD CONSTRAINT `psychologist_schedules_ibfk_1` FOREIGN KEY (`psychologist_id`) REFERENCES `psychologists` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
