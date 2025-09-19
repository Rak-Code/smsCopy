-- Fix role enum truncation issue
-- This script updates the platform_admins table to support both SUPER_ADMIN and PLATFORM_ADMIN roles

USE school_management;

-- Update the role column to support both SUPER_ADMIN and PLATFORM_ADMIN
ALTER TABLE platform_admins 
MODIFY role ENUM('SUPER_ADMIN', 'PLATFORM_ADMIN') NOT NULL DEFAULT 'SUPER_ADMIN';

-- Verify the change
DESCRIBE platform_admins;

-- Optional: Show current data in the table
SELECT admin_id, username, role, status FROM platform_admins;