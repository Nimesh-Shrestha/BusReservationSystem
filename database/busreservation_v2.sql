-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 23, 2026 at 02:10 PM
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
-- Database: `busreservation_v2`
--

-- --------------------------------------------------------

--
-- Table structure for table `admin`
--

CREATE TABLE `admin` (
  `admin_id` int(11) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `full_name` varchar(100) NOT NULL DEFAULT 'Administrator'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `admin`
--

INSERT INTO `admin` (`admin_id`, `username`, `password_hash`, `full_name`) VALUES
(1, 'admin', 'pbkdf2$120000$Vi07+UR/ShwnracLXVGDaQ==$EvIE5xb2TlwyRBn9/u6/5iFBi/v87Uy1yIKAWMFay0s=', 'Administrator');

-- --------------------------------------------------------

--
-- Table structure for table `booking`
--

CREATE TABLE `booking` (
  `booking_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `schedule_id` int(11) NOT NULL,
  `from_stop` varchar(80) NOT NULL,
  `to_stop` varchar(80) NOT NULL,
  `from_km` decimal(8,2) NOT NULL,
  `to_km` decimal(8,2) NOT NULL,
  `board_at` datetime NOT NULL,
  `alight_at` datetime NOT NULL,
  `seat_count` int(11) NOT NULL,
  `total_fare` decimal(10,2) NOT NULL,
  `status` enum('CONFIRMED','CANCELLED') NOT NULL DEFAULT 'CONFIRMED',
  `booked_at` datetime NOT NULL DEFAULT current_timestamp(),
  `cancelled_at` datetime DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `booking`
--

INSERT INTO `booking` (`booking_id`, `user_id`, `schedule_id`, `from_stop`, `to_stop`, `from_km`, `to_km`, `board_at`, `alight_at`, `seat_count`, `total_fare`, `status`, `booked_at`, `cancelled_at`) VALUES
(1, 1, 7, 'Kathmandu', 'Narayangarh', 0.00, 145.00, '2026-10-02 06:30:00', '2026-10-02 11:00:00', 4, 3600.00, 'CONFIRMED', '2026-10-01 14:38:12', NULL);

-- --------------------------------------------------------

--
-- Table structure for table `booking_seat`
--

CREATE TABLE `booking_seat` (
  `booking_id` int(11) NOT NULL,
  `seat_no` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `booking_seat`
--

INSERT INTO `booking_seat` (`booking_id`, `seat_no`) VALUES
(1, 1),
(1, 2),
(1, 5),
(1, 6);

-- --------------------------------------------------------

--
-- Table structure for table `bus`
--

CREATE TABLE `bus` (
  `bus_id` int(11) NOT NULL,
  `bus_name` varchar(80) NOT NULL,
  `bus_number` varchar(30) NOT NULL,
  `bus_type` varchar(20) NOT NULL DEFAULT 'Normal',
  `total_seats` int(11) NOT NULL CHECK (`total_seats` between 1 and 60),
  `status` enum('Active','Inactive') NOT NULL DEFAULT 'Active'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `bus`
--

INSERT INTO `bus` (`bus_id`, `bus_name`, `bus_number`, `bus_type`, `total_seats`, `status`) VALUES
(1, 'Green Line', 'BA 1 KHA 1001', 'Tourist', 32, 'Active'),
(2, 'Sajha Express', 'BA 2 KHA 2002', 'Deluxe', 36, 'Active'),
(3, 'Mountain Rider', 'BA 3 KHA 3003', 'AC', 40, 'Active');

-- --------------------------------------------------------

--
-- Table structure for table `route`
--

CREATE TABLE `route` (
  `route_id` int(11) NOT NULL,
  `source` varchar(80) NOT NULL,
  `destination` varchar(80) NOT NULL,
  `distance_km` decimal(8,2) NOT NULL CHECK (`distance_km` > 0),
  `duration_min` int(11) NOT NULL DEFAULT 0,
  `fixed_fare` decimal(10,2) NOT NULL CHECK (`fixed_fare` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `route`
--

INSERT INTO `route` (`route_id`, `source`, `destination`, `distance_km`, `duration_min`, `fixed_fare`) VALUES
(1, 'Kathmandu', 'Pokhara', 200.00, 360, 1200.00),
(2, 'Pokhara', 'Kathmandu', 200.00, 360, 1200.00),
(3, 'Kathmandu', 'Narayangarh', 145.00, 270, 900.00),
(4, 'Dhulikhel', 'Kathmandu', 80.00, 120, 200.00);

-- --------------------------------------------------------

--
-- Table structure for table `route_stop`
--

CREATE TABLE `route_stop` (
  `stop_id` int(11) NOT NULL,
  `route_id` int(11) NOT NULL,
  `stop_name` varchar(80) NOT NULL,
  `distance_km` decimal(8,2) NOT NULL,
  `minutes_from_start` int(11) NOT NULL DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `route_stop`
--

INSERT INTO `route_stop` (`stop_id`, `route_id`, `stop_name`, `distance_km`, `minutes_from_start`) VALUES
(1, 1, 'Kathmandu', 0.00, 0),
(2, 1, 'Naubise', 27.00, 45),
(3, 1, 'Mugling', 110.00, 180),
(4, 1, 'Dumre', 145.00, 240),
(5, 1, 'Pokhara', 200.00, 360),
(6, 2, 'Pokhara', 0.00, 0),
(7, 2, 'Dumre', 55.00, 120),
(8, 2, 'Mugling', 90.00, 180),
(9, 2, 'Naubise', 173.00, 315),
(10, 2, 'Kathmandu', 200.00, 360),
(11, 3, 'Kathmandu', 0.00, 0),
(12, 3, 'Naubise', 27.00, 45),
(13, 3, 'Mugling', 110.00, 180),
(14, 3, 'Narayangarh', 145.00, 270),
(15, 4, 'Dhulikhel', 0.00, 0),
(16, 4, 'Kathmandu', 80.00, 120);

-- --------------------------------------------------------

--
-- Table structure for table `schedule`
--

CREATE TABLE `schedule` (
  `schedule_id` int(11) NOT NULL,
  `bus_id` int(11) NOT NULL,
  `route_id` int(11) NOT NULL,
  `travel_date` date NOT NULL,
  `departure_time` time NOT NULL,
  `status` enum('Active','Cancelled') NOT NULL DEFAULT 'Active'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `schedule`
--

INSERT INTO `schedule` (`schedule_id`, `bus_id`, `route_id`, `travel_date`, `departure_time`, `status`) VALUES
(1, 1, 1, '2026-10-06', '07:00:00', 'Cancelled'),
(2, 2, 1, '2026-10-01', '08:30:00', 'Active'),
(3, 3, 2, '2026-10-01', '07:30:00', 'Active'),
(4, 2, 3, '2026-12-25', '09:00:00', 'Active'),
(5, 1, 1, '2026-10-02', '07:00:00', 'Active'),
(6, 1, 2, '2026-10-03', '07:00:00', 'Active'),
(7, 3, 3, '2026-10-02', '06:30:00', 'Active');

-- --------------------------------------------------------

--
-- Table structure for table `seat_block`
--

CREATE TABLE `seat_block` (
  `schedule_id` int(11) NOT NULL,
  `seat_no` int(11) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `full_name` varchar(100) NOT NULL,
  `username` varchar(50) NOT NULL,
  `password_hash` varchar(255) NOT NULL,
  `phone` varchar(15) NOT NULL,
  `email` varchar(100) NOT NULL,
  `status` enum('Active','Blocked') NOT NULL DEFAULT 'Active',
  `created_at` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `full_name`, `username`, `password_hash`, `phone`, `email`, `status`, `created_at`) VALUES
(1, 'Ram Sharma', 'ram123', 'pbkdf2$120000$bzwGUrkJft4Jemc6+zz0lw==$ANFqawNeSkvBphFeBcNUcYLXVZXn78V5k4JFhTYFMLM=', '9999999999', 'ram@hotmail.com', 'Active', '2026-09-30 11:23:16');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `admin`
--
ALTER TABLE `admin`
  ADD PRIMARY KEY (`admin_id`),
  ADD UNIQUE KEY `username` (`username`);

--
-- Indexes for table `booking`
--
ALTER TABLE `booking`
  ADD PRIMARY KEY (`booking_id`),
  ADD KEY `user_id` (`user_id`),
  ADD KEY `idx_booking_sched` (`schedule_id`,`status`);

--
-- Indexes for table `booking_seat`
--
ALTER TABLE `booking_seat`
  ADD PRIMARY KEY (`booking_id`,`seat_no`);

--
-- Indexes for table `bus`
--
ALTER TABLE `bus`
  ADD PRIMARY KEY (`bus_id`),
  ADD UNIQUE KEY `bus_number` (`bus_number`);

--
-- Indexes for table `route`
--
ALTER TABLE `route`
  ADD PRIMARY KEY (`route_id`);

--
-- Indexes for table `route_stop`
--
ALTER TABLE `route_stop`
  ADD PRIMARY KEY (`stop_id`),
  ADD UNIQUE KEY `uq_route_km` (`route_id`,`distance_km`),
  ADD UNIQUE KEY `uq_route_name` (`route_id`,`stop_name`);

--
-- Indexes for table `schedule`
--
ALTER TABLE `schedule`
  ADD PRIMARY KEY (`schedule_id`),
  ADD UNIQUE KEY `uq_bus_trip` (`bus_id`,`travel_date`,`departure_time`),
  ADD KEY `route_id` (`route_id`);

--
-- Indexes for table `seat_block`
--
ALTER TABLE `seat_block`
  ADD PRIMARY KEY (`schedule_id`,`seat_no`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `username` (`username`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `admin`
--
ALTER TABLE `admin`
  MODIFY `admin_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `booking`
--
ALTER TABLE `booking`
  MODIFY `booking_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT for table `bus`
--
ALTER TABLE `bus`
  MODIFY `bus_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `route`
--
ALTER TABLE `route`
  MODIFY `route_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=5;

--
-- AUTO_INCREMENT for table `route_stop`
--
ALTER TABLE `route_stop`
  MODIFY `stop_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- AUTO_INCREMENT for table `schedule`
--
ALTER TABLE `schedule`
  MODIFY `schedule_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `booking`
--
ALTER TABLE `booking`
  ADD CONSTRAINT `booking_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  ADD CONSTRAINT `booking_ibfk_2` FOREIGN KEY (`schedule_id`) REFERENCES `schedule` (`schedule_id`);

--
-- Constraints for table `booking_seat`
--
ALTER TABLE `booking_seat`
  ADD CONSTRAINT `booking_seat_ibfk_1` FOREIGN KEY (`booking_id`) REFERENCES `booking` (`booking_id`) ON DELETE CASCADE;

--
-- Constraints for table `route_stop`
--
ALTER TABLE `route_stop`
  ADD CONSTRAINT `route_stop_ibfk_1` FOREIGN KEY (`route_id`) REFERENCES `route` (`route_id`) ON DELETE CASCADE;

--
-- Constraints for table `schedule`
--
ALTER TABLE `schedule`
  ADD CONSTRAINT `schedule_ibfk_1` FOREIGN KEY (`bus_id`) REFERENCES `bus` (`bus_id`),
  ADD CONSTRAINT `schedule_ibfk_2` FOREIGN KEY (`route_id`) REFERENCES `route` (`route_id`);

--
-- Constraints for table `seat_block`
--
ALTER TABLE `seat_block`
  ADD CONSTRAINT `seat_block_ibfk_1` FOREIGN KEY (`schedule_id`) REFERENCES `schedule` (`schedule_id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
