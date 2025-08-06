package com.cryptochat.steganography;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.Arrays;
import java.util.List;

/**
 * Image processing utility for steganography operations
 * Handles image loading, saving, format conversion, and validation
 */
public class ImageProcessor {
    
    private static final List<String> SUPPORTED_FORMATS = Arrays.asList("PNG", "BMP", "TIFF");
    private static final List<String> READABLE_FORMATS = Arrays.asList("PNG", "BMP", "TIFF", "JPG", "JPEG", "GIF");
    private static final String DEFAULT_OUTPUT_FORMAT = "PNG";
    
    /**
     * Load an image from file
     * 
     * @param file The image file to load
     * @return BufferedImage object
     * @throws IOException if file cannot be read or is not a valid image
     */
    public static BufferedImage loadImage(File file) throws IOException {
        if (file == null || !file.exists()) {
            throw new IOException("Image file does not exist");
        }
        
        if (!file.canRead()) {
            throw new IOException("Cannot read image file: " + file.getAbsolutePath());
        }
        
        String fileName = file.getName().toLowerCase();
        String extension = getFileExtension(fileName);
        
        if (!READABLE_FORMATS.contains(extension.toUpperCase())) {
            throw new IOException("Unsupported image format: " + extension);
        }
        
        BufferedImage image = ImageIO.read(file);
        if (image == null) {
            throw new IOException("Failed to load image: " + file.getAbsolutePath());
        }
        
        return image;
    }
    
    /**
     * Load an image from byte array
     * 
     * @param imageData The image data as byte array
     * @return BufferedImage object
     * @throws IOException if data cannot be read as image
     */
    public static BufferedImage loadImage(byte[] imageData) throws IOException {
        if (imageData == null || imageData.length == 0) {
            throw new IOException("Image data is null or empty");
        }
        
        ByteArrayInputStream inputStream = new ByteArrayInputStream(imageData);
        BufferedImage image = ImageIO.read(inputStream);
        
        if (image == null) {
            throw new IOException("Failed to load image from byte array");
        }
        
        return image;
    }
    
    /**
     * Save an image to file
     * 
     * @param image The image to save
     * @param file The output file
     * @param format The image format (PNG, BMP, TIFF)
     * @throws IOException if image cannot be saved
     */
    public static void saveImage(BufferedImage image, File file, String format) throws IOException {
        if (image == null) {
            throw new IOException("Image cannot be null");
        }
        
        if (file == null) {
            throw new IOException("Output file cannot be null");
        }
        
        String formatUpper = format.toUpperCase();
        if (!SUPPORTED_FORMATS.contains(formatUpper)) {
            throw new IOException("Unsupported output format: " + format + 
                ". Supported formats: " + SUPPORTED_FORMATS);
        }
        
        // Ensure parent directory exists
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            if (!parentDir.mkdirs()) {
                throw new IOException("Failed to create parent directory: " + parentDir.getAbsolutePath());
            }
        }
        
        // Convert image if necessary for the output format
        BufferedImage outputImage = convertImageForFormat(image, formatUpper);
        
        boolean success = ImageIO.write(outputImage, formatUpper, file);
        if (!success) {
            throw new IOException("Failed to save image to: " + file.getAbsolutePath());
        }
    }
    
    /**
     * Save an image to file with default PNG format
     * 
     * @param image The image to save
     * @param file The output file
     * @throws IOException if image cannot be saved
     */
    public static void saveImage(BufferedImage image, File file) throws IOException {
        saveImage(image, file, DEFAULT_OUTPUT_FORMAT);
    }
    
    /**
     * Convert image to byte array
     * 
     * @param image The image to convert
     * @param format The output format
     * @return Image data as byte array
     * @throws IOException if conversion fails
     */
    public static byte[] imageToBytes(BufferedImage image, String format) throws IOException {
        if (image == null) {
            throw new IOException("Image cannot be null");
        }
        
        String formatUpper = format.toUpperCase();
        if (!SUPPORTED_FORMATS.contains(formatUpper)) {
            throw new IOException("Unsupported format: " + format);
        }
        
        BufferedImage outputImage = convertImageForFormat(image, formatUpper);
        
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        boolean success = ImageIO.write(outputImage, formatUpper, outputStream);
        
        if (!success) {
            throw new IOException("Failed to convert image to byte array");
        }
        
        return outputStream.toByteArray();
    }
    
    /**
     * Convert image to byte array with default PNG format
     * 
     * @param image The image to convert
     * @return Image data as byte array
     * @throws IOException if conversion fails
     */
    public static byte[] imageToBytes(BufferedImage image) throws IOException {
        return imageToBytes(image, DEFAULT_OUTPUT_FORMAT);
    }
    
    /**
     * Check if a file is a supported image format for steganography
     * 
     * @param file The file to check
     * @return true if file is supported for steganography
     */
    public static boolean isSupportedForSteganography(File file) {
        if (file == null || !file.exists()) {
            return false;
        }
        
        String extension = getFileExtension(file.getName()).toUpperCase();
        return SUPPORTED_FORMATS.contains(extension);
    }
    
    /**
     * Check if a file is a readable image format
     * 
     * @param file The file to check
     * @return true if file is a readable image
     */
    public static boolean isReadableImage(File file) {
        if (file == null || !file.exists()) {
            return false;
        }
        
        String extension = getFileExtension(file.getName()).toUpperCase();
        return READABLE_FORMATS.contains(extension);
    }
    
    /**
     * Convert image format if necessary for steganography
     * 
     * @param originalImage The original image
     * @return Image suitable for steganography (PNG format)
     * @throws IOException if conversion fails
     */
    public static BufferedImage prepareForSteganography(BufferedImage originalImage) throws IOException {
        if (originalImage == null) {
            throw new IOException("Original image cannot be null");
        }
        
        // Convert to RGB if necessary
        if (originalImage.getType() != BufferedImage.TYPE_INT_RGB) {
            BufferedImage rgbImage = new BufferedImage(
                originalImage.getWidth(),
                originalImage.getHeight(),
                BufferedImage.TYPE_INT_RGB
            );
            
            Graphics2D g2d = rgbImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.drawImage(originalImage, 0, 0, null);
            g2d.dispose();
            
            return rgbImage;
        }
        
        return originalImage;
    }
    
    /**
     * Resize image while maintaining aspect ratio
     * 
     * @param originalImage The original image
     * @param maxWidth Maximum width
     * @param maxHeight Maximum height
     * @return Resized image
     */
    public static BufferedImage resizeImage(BufferedImage originalImage, int maxWidth, int maxHeight) {
        if (originalImage == null) {
            return null;
        }
        
        int originalWidth = originalImage.getWidth();
        int originalHeight = originalImage.getHeight();
        
        // Calculate new dimensions while maintaining aspect ratio
        double widthRatio = (double) maxWidth / originalWidth;
        double heightRatio = (double) maxHeight / originalHeight;
        double ratio = Math.min(widthRatio, heightRatio);
        
        int newWidth = (int) (originalWidth * ratio);
        int newHeight = (int) (originalHeight * ratio);
        
        // If no resizing needed, return original
        if (newWidth == originalWidth && newHeight == originalHeight) {
            return originalImage;
        }
        
        BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resizedImage.createGraphics();
        
        // Set high-quality rendering hints
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        g2d.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
        g2d.dispose();
        
        return resizedImage;
    }
    
    /**
     * Get image information
     * 
     * @param image The image to analyze
     * @return ImageInfo object with image details
     */
    public static ImageInfo getImageInfo(BufferedImage image) {
        if (image == null) {
            return null;
        }
        
        int width = image.getWidth();
        int height = image.getHeight();
        int type = image.getType();
        String typeString = getImageTypeString(type);
        int maxCapacity = SteganographyEngine.calculateMaxCapacity(image);
        boolean hasHiddenData = SteganographyEngine.hasHiddenData(image);
        
        return new ImageInfo(width, height, type, typeString, maxCapacity, hasHiddenData);
    }
    
    /**
     * Validate image for steganography operations
     * 
     * @param image The image to validate
     * @param messageLength Length of message to hide (optional)
     * @throws IOException if image is not suitable for steganography
     */
    public static void validateForSteganography(BufferedImage image, Integer messageLength) throws IOException {
        if (image == null) {
            throw new IOException("Image cannot be null");
        }
        
        if (image.getWidth() <= 0 || image.getHeight() <= 0) {
            throw new IOException("Invalid image dimensions");
        }
        
        int maxCapacity = SteganographyEngine.calculateMaxCapacity(image);
        if (maxCapacity <= 0) {
            throw new IOException("Image has no capacity for steganography");
        }
        
        if (messageLength != null && messageLength > maxCapacity) {
            throw new IOException(
                String.format("Message too large for image. Max capacity: %d bytes, Message: %d bytes",
                maxCapacity, messageLength)
            );
        }
    }
    
    // Private helper methods
    
    private static String getFileExtension(String fileName) {
        int lastDotIndex = fileName.lastIndexOf('.');
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            return "";
        }
        return fileName.substring(lastDotIndex + 1);
    }
    
    private static BufferedImage convertImageForFormat(BufferedImage image, String format) {
        // PNG and TIFF support transparency, BMP does not
        if ("BMP".equals(format) && image.getType() != BufferedImage.TYPE_INT_RGB) {
            BufferedImage rgbImage = new BufferedImage(
                image.getWidth(),
                image.getHeight(),
                BufferedImage.TYPE_INT_RGB
            );
            
            Graphics2D g2d = rgbImage.createGraphics();
            g2d.setColor(Color.WHITE); // Set white background for BMP
            g2d.fillRect(0, 0, image.getWidth(), image.getHeight());
            g2d.drawImage(image, 0, 0, null);
            g2d.dispose();
            
            return rgbImage;
        }
        
        return image;
    }
    
    private static String getImageTypeString(int type) {
        switch (type) {
            case BufferedImage.TYPE_INT_RGB: return "RGB";
            case BufferedImage.TYPE_INT_ARGB: return "ARGB";
            case BufferedImage.TYPE_INT_ARGB_PRE: return "ARGB_PRE";
            case BufferedImage.TYPE_INT_BGR: return "BGR";
            case BufferedImage.TYPE_3BYTE_BGR: return "3BYTE_BGR";
            case BufferedImage.TYPE_4BYTE_ABGR: return "4BYTE_ABGR";
            case BufferedImage.TYPE_4BYTE_ABGR_PRE: return "4BYTE_ABGR_PRE";
            case BufferedImage.TYPE_BYTE_GRAY: return "BYTE_GRAY";
            case BufferedImage.TYPE_USHORT_GRAY: return "USHORT_GRAY";
            case BufferedImage.TYPE_BYTE_BINARY: return "BYTE_BINARY";
            case BufferedImage.TYPE_BYTE_INDEXED: return "BYTE_INDEXED";
            case BufferedImage.TYPE_USHORT_565_RGB: return "USHORT_565_RGB";
            case BufferedImage.TYPE_USHORT_555_RGB: return "USHORT_555_RGB";
            default: return "CUSTOM";
        }
    }
    
    /**
     * Image information class
     */
    public static class ImageInfo {
        private final int width;
        private final int height;
        private final int type;
        private final String typeString;
        private final int maxCapacity;
        private final boolean hasHiddenData;
        
        public ImageInfo(int width, int height, int type, String typeString, 
                        int maxCapacity, boolean hasHiddenData) {
            this.width = width;
            this.height = height;
            this.type = type;
            this.typeString = typeString;
            this.maxCapacity = maxCapacity;
            this.hasHiddenData = hasHiddenData;
        }
        
        public int getWidth() { return width; }
        public int getHeight() { return height; }
        public int getType() { return type; }
        public String getTypeString() { return typeString; }
        public int getMaxCapacity() { return maxCapacity; }
        public boolean hasHiddenData() { return hasHiddenData; }
        public int getTotalPixels() { return width * height; }
        
        @Override
        public String toString() {
            return String.format(
                "ImageInfo{width=%d, height=%d, type=%s, maxCapacity=%d bytes, hasHiddenData=%s}",
                width, height, typeString, maxCapacity, hasHiddenData
            );
        }
    }
}