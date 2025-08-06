package com.cryptochat.steganography;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Steganography engine for hiding and extracting messages in images
 * Uses LSB (Least Significant Bit) technique to embed data in image pixels
 */
public class SteganographyEngine {
    
    private static final String MESSAGE_DELIMITER = "###END_OF_MESSAGE###";
    private static final int BITS_PER_BYTE = 8;
    private static final int CHANNELS_PER_PIXEL = 3; // RGB
    
    /**
     * Hide a text message in an image using LSB steganography
     * 
     * @param image The carrier image
     * @param message The message to hide
     * @return Modified image with hidden message
     * @throws SteganographyException if the message is too large for the image
     */
    public static BufferedImage hideMessage(BufferedImage image, String message) throws SteganographyException {
        if (image == null) {
            throw new SteganographyException("Image cannot be null");
        }
        
        if (message == null || message.isEmpty()) {
            throw new SteganographyException("Message cannot be null or empty");
        }
        
        // Add delimiter to mark end of message
        String messageWithDelimiter = message + MESSAGE_DELIMITER;
        byte[] messageBytes = messageWithDelimiter.getBytes(StandardCharsets.UTF_8);
        
        // Check if image can hold the message
        int maxCapacity = calculateMaxCapacity(image);
        if (messageBytes.length > maxCapacity) {
            throw new SteganographyException(
                String.format("Message too large. Max capacity: %d bytes, Message size: %d bytes", 
                maxCapacity, messageBytes.length)
            );
        }
        
        // Create a copy of the image to avoid modifying the original
        BufferedImage stegoImage = deepCopyImage(image);
        
        // Convert message to bits
        boolean[] messageBits = bytesToBits(messageBytes);
        
        // Hide bits in image pixels
        int bitIndex = 0;
        int width = stegoImage.getWidth();
        int height = stegoImage.getHeight();
        
        outerLoop:
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (bitIndex >= messageBits.length) {
                    break outerLoop;
                }
                
                int pixel = stegoImage.getRGB(x, y);
                int newPixel = hideDataInPixel(pixel, messageBits, bitIndex);
                stegoImage.setRGB(x, y, newPixel);
                
                bitIndex += CHANNELS_PER_PIXEL; // We use 3 bits per pixel (RGB)
            }
        }
        
        return stegoImage;
    }
    
    /**
     * Hide binary data in an image
     * 
     * @param image The carrier image
     * @param data The binary data to hide
     * @return Modified image with hidden data
     * @throws SteganographyException if the data is too large for the image
     */
    public static BufferedImage hideData(BufferedImage image, byte[] data) throws SteganographyException {
        if (image == null) {
            throw new SteganographyException("Image cannot be null");
        }
        
        if (data == null || data.length == 0) {
            throw new SteganographyException("Data cannot be null or empty");
        }
        
        // Add length header and delimiter
        ByteArrayOutputStream dataStream = new ByteArrayOutputStream();
        try {
            // Write data length as 4 bytes
            dataStream.write(intToBytes(data.length));
            // Write actual data
            dataStream.write(data);
            // Write delimiter
            dataStream.write(MESSAGE_DELIMITER.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new SteganographyException("Failed to prepare data for hiding", e);
        }
        
        byte[] dataWithHeader = dataStream.toByteArray();
        
        // Check capacity
        int maxCapacity = calculateMaxCapacity(image);
        if (dataWithHeader.length > maxCapacity) {
            throw new SteganographyException(
                String.format("Data too large. Max capacity: %d bytes, Data size: %d bytes", 
                maxCapacity, dataWithHeader.length)
            );
        }
        
        // Create a copy of the image
        BufferedImage stegoImage = deepCopyImage(image);
        
        // Convert data to bits
        boolean[] dataBits = bytesToBits(dataWithHeader);
        
        // Hide bits in image pixels
        int bitIndex = 0;
        int width = stegoImage.getWidth();
        int height = stegoImage.getHeight();
        
        outerLoop:
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (bitIndex >= dataBits.length) {
                    break outerLoop;
                }
                
                int pixel = stegoImage.getRGB(x, y);
                int newPixel = hideDataInPixel(pixel, dataBits, bitIndex);
                stegoImage.setRGB(x, y, newPixel);
                
                bitIndex += CHANNELS_PER_PIXEL;
            }
        }
        
        return stegoImage;
    }
    
    /**
     * Extract hidden message from an image
     * 
     * @param image The image containing hidden message
     * @return The extracted message
     * @throws SteganographyException if no message is found or extraction fails
     */
    public static String extractMessage(BufferedImage image) throws SteganographyException {
        if (image == null) {
            throw new SteganographyException("Image cannot be null");
        }
        
        try {
            // Extract bits from image
            boolean[] extractedBits = extractBitsFromImage(image);
            
            // Convert bits to bytes
            byte[] extractedBytes = bitsToBytes(extractedBits);
            
            // Convert bytes to string and find delimiter
            String extractedText = new String(extractedBytes, StandardCharsets.UTF_8);
            int delimiterIndex = extractedText.indexOf(MESSAGE_DELIMITER);
            
            if (delimiterIndex == -1) {
                throw new SteganographyException("No hidden message found in image");
            }
            
            return extractedText.substring(0, delimiterIndex);
            
        } catch (Exception e) {
            throw new SteganographyException("Failed to extract message from image", e);
        }
    }
    
    /**
     * Extract hidden binary data from an image
     * 
     * @param image The image containing hidden data
     * @return The extracted binary data
     * @throws SteganographyException if no data is found or extraction fails
     */
    public static byte[] extractData(BufferedImage image) throws SteganographyException {
        if (image == null) {
            throw new SteganographyException("Image cannot be null");
        }
        
        try {
            // Extract bits from image
            boolean[] extractedBits = extractBitsFromImage(image);
            
            // Convert bits to bytes
            byte[] extractedBytes = bitsToBytes(extractedBits);
            
            // Read data length from first 4 bytes
            if (extractedBytes.length < 4) {
                throw new SteganographyException("Insufficient data in image");
            }
            
            int dataLength = bytesToInt(Arrays.copyOfRange(extractedBytes, 0, 4));
            
            if (dataLength <= 0 || dataLength > extractedBytes.length - 4) {
                throw new SteganographyException("Invalid data length in image");
            }
            
            // Extract actual data
            byte[] actualData = Arrays.copyOfRange(extractedBytes, 4, 4 + dataLength);
            
            // Verify delimiter exists after data
            int delimiterStart = 4 + dataLength;
            if (delimiterStart + MESSAGE_DELIMITER.length() <= extractedBytes.length) {
                String delimiter = new String(
                    Arrays.copyOfRange(extractedBytes, delimiterStart, 
                    delimiterStart + MESSAGE_DELIMITER.length()), 
                    StandardCharsets.UTF_8
                );
                
                if (!MESSAGE_DELIMITER.equals(delimiter)) {
                    throw new SteganographyException("Data integrity check failed");
                }
            }
            
            return actualData;
            
        } catch (Exception e) {
            throw new SteganographyException("Failed to extract data from image", e);
        }
    }
    
    /**
     * Check if an image contains hidden data
     * 
     * @param image The image to check
     * @return true if hidden data is detected
     */
    public static boolean hasHiddenData(BufferedImage image) {
        try {
            extractMessage(image);
            return true;
        } catch (SteganographyException e) {
            try {
                extractData(image);
                return true;
            } catch (SteganographyException e2) {
                return false;
            }
        }
    }
    
    /**
     * Calculate maximum capacity of an image in bytes
     * 
     * @param image The image to analyze
     * @return Maximum number of bytes that can be hidden
     */
    public static int calculateMaxCapacity(BufferedImage image) {
        if (image == null) {
            return 0;
        }
        
        int totalPixels = image.getWidth() * image.getHeight();
        int totalBits = totalPixels * CHANNELS_PER_PIXEL; // 3 bits per pixel (RGB)
        return totalBits / BITS_PER_BYTE; // Convert to bytes
    }
    
    /**
     * Get steganography statistics for an image
     * 
     * @param image The image to analyze
     * @param messageLength Length of message to hide (optional)
     * @return Statistics about steganography capacity and usage
     */
    public static SteganographyStats getStats(BufferedImage image, Integer messageLength) {
        if (image == null) {
            return new SteganographyStats(0, 0, 0, 0, false);
        }
        
        int maxCapacity = calculateMaxCapacity(image);
        int usedCapacity = messageLength != null ? messageLength : 0;
        int remainingCapacity = maxCapacity - usedCapacity;
        double usagePercentage = maxCapacity > 0 ? (double) usedCapacity / maxCapacity * 100 : 0;
        boolean hasHiddenData = hasHiddenData(image);
        
        return new SteganographyStats(maxCapacity, usedCapacity, remainingCapacity, usagePercentage, hasHiddenData);
    }
    
    // Private helper methods
    
    private static BufferedImage deepCopyImage(BufferedImage original) {
        BufferedImage copy = new BufferedImage(
            original.getWidth(), 
            original.getHeight(), 
            original.getType()
        );
        
        for (int x = 0; x < original.getWidth(); x++) {
            for (int y = 0; y < original.getHeight(); y++) {
                copy.setRGB(x, y, original.getRGB(x, y));
            }
        }
        
        return copy;
    }
    
    private static boolean[] bytesToBits(byte[] bytes) {
        boolean[] bits = new boolean[bytes.length * BITS_PER_BYTE];
        
        for (int i = 0; i < bytes.length; i++) {
            for (int j = 0; j < BITS_PER_BYTE; j++) {
                bits[i * BITS_PER_BYTE + j] = ((bytes[i] >> (7 - j)) & 1) == 1;
            }
        }
        
        return bits;
    }
    
    private static byte[] bitsToBytes(boolean[] bits) {
        int byteCount = (bits.length + BITS_PER_BYTE - 1) / BITS_PER_BYTE; // Ceiling division
        byte[] bytes = new byte[byteCount];
        
        for (int i = 0; i < bits.length; i++) {
            if (bits[i]) {
                int byteIndex = i / BITS_PER_BYTE;
                int bitIndex = i % BITS_PER_BYTE;
                bytes[byteIndex] |= (1 << (7 - bitIndex));
            }
        }
        
        return bytes;
    }
    
    private static int hideDataInPixel(int pixel, boolean[] data, int startIndex) {
        int red = (pixel >> 16) & 0xFF;
        int green = (pixel >> 8) & 0xFF;
        int blue = pixel & 0xFF;
        
        // Modify LSB of each color channel
        if (startIndex < data.length) {
            red = (red & 0xFE) | (data[startIndex] ? 1 : 0);
        }
        if (startIndex + 1 < data.length) {
            green = (green & 0xFE) | (data[startIndex + 1] ? 1 : 0);
        }
        if (startIndex + 2 < data.length) {
            blue = (blue & 0xFE) | (data[startIndex + 2] ? 1 : 0);
        }
        
        return (red << 16) | (green << 8) | blue;
    }
    
    private static boolean[] extractBitsFromImage(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int maxBits = width * height * CHANNELS_PER_PIXEL;
        
        boolean[] bits = new boolean[maxBits];
        int bitIndex = 0;
        
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = image.getRGB(x, y);
                
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;
                
                bits[bitIndex++] = (red & 1) == 1;
                bits[bitIndex++] = (green & 1) == 1;
                bits[bitIndex++] = (blue & 1) == 1;
            }
        }
        
        return bits;
    }
    
    private static byte[] intToBytes(int value) {
        return new byte[] {
            (byte) (value >> 24),
            (byte) (value >> 16),
            (byte) (value >> 8),
            (byte) value
        };
    }
    
    private static int bytesToInt(byte[] bytes) {
        return ((bytes[0] & 0xFF) << 24) |
               ((bytes[1] & 0xFF) << 16) |
               ((bytes[2] & 0xFF) << 8) |
               (bytes[3] & 0xFF);
    }
    
    /**
     * Statistics class for steganography operations
     */
    public static class SteganographyStats {
        private final int maxCapacity;
        private final int usedCapacity;
        private final int remainingCapacity;
        private final double usagePercentage;
        private final boolean hasHiddenData;
        
        public SteganographyStats(int maxCapacity, int usedCapacity, int remainingCapacity, 
                                double usagePercentage, boolean hasHiddenData) {
            this.maxCapacity = maxCapacity;
            this.usedCapacity = usedCapacity;
            this.remainingCapacity = remainingCapacity;
            this.usagePercentage = usagePercentage;
            this.hasHiddenData = hasHiddenData;
        }
        
        public int getMaxCapacity() { return maxCapacity; }
        public int getUsedCapacity() { return usedCapacity; }
        public int getRemainingCapacity() { return remainingCapacity; }
        public double getUsagePercentage() { return usagePercentage; }
        public boolean hasHiddenData() { return hasHiddenData; }
        
        @Override
        public String toString() {
            return String.format(
                "SteganographyStats{maxCapacity=%d, usedCapacity=%d, remainingCapacity=%d, " +
                "usagePercentage=%.2f%%, hasHiddenData=%s}",
                maxCapacity, usedCapacity, remainingCapacity, usagePercentage, hasHiddenData
            );
        }
    }
    
    /**
     * Custom exception for steganography operations
     */
    public static class SteganographyException extends Exception {
        public SteganographyException(String message) {
            super(message);
        }
        
        public SteganographyException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}