package com.example.rentdavao.util;

import android.content.ContentResolver;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.util.Base64;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** Shrinks photos into small text that fits in the Realtime Database, and turns it back. */
public final class ImageCompressor {

    private static final int MAX_DIMENSION = 800;
    private static final int MAX_BYTES = 150 * 1024;
    private static final int START_QUALITY = 80;
    private static final int MIN_QUALITY = 30;

    private ImageCompressor() {
    }

    /** Does slow work, so call it away from the main thread. */
    public static String compressToBase64(ContentResolver resolver, Uri uri) throws IOException {
        Bitmap bitmap = rotateUpright(resolver, uri, scaleDown(decodeSampled(resolver, uri)));

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        int quality = START_QUALITY;
        do {
            output.reset();
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output);
            quality -= 10;
        } while (output.size() > MAX_BYTES && quality >= MIN_QUALITY);

        return Base64.encodeToString(output.toByteArray(), Base64.NO_WRAP);
    }

    /** Returns null when there is no photo. */
    public static Bitmap decode(String base64) {
        if (base64 == null || base64.isEmpty()) {
            return null;
        }
        byte[] bytes = Base64.decode(base64, Base64.NO_WRAP);
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
    }

    private static Bitmap decodeSampled(ContentResolver resolver, Uri uri) throws IOException {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        try (InputStream input = resolver.openInputStream(uri)) {
            BitmapFactory.decodeStream(input, null, options);
        }

        int largestSide = Math.max(options.outWidth, options.outHeight);
        options.inSampleSize = 1;
        while (largestSide / (options.inSampleSize * 2) >= MAX_DIMENSION) {
            options.inSampleSize *= 2;
        }
        options.inJustDecodeBounds = false;

        Bitmap bitmap;
        try (InputStream input = resolver.openInputStream(uri)) {
            bitmap = BitmapFactory.decodeStream(input, null, options);
        }
        if (bitmap == null) {
            throw new IOException("This file could not be read as an image");
        }
        return bitmap;
    }

    private static Bitmap scaleDown(Bitmap bitmap) {
        int largestSide = Math.max(bitmap.getWidth(), bitmap.getHeight());
        if (largestSide <= MAX_DIMENSION) {
            return bitmap;
        }
        float scale = (float) MAX_DIMENSION / largestSide;
        return Bitmap.createScaledBitmap(bitmap, Math.round(bitmap.getWidth() * scale),
                Math.round(bitmap.getHeight() * scale), true);
    }

    /** Phone cameras often save photos sideways with a note saying how to turn them. */
    private static Bitmap rotateUpright(ContentResolver resolver, Uri uri, Bitmap bitmap)
            throws IOException {
        int orientation;
        try (InputStream input = resolver.openInputStream(uri)) {
            orientation = new ExifInterface(input).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
        }

        int degrees;
        if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
            degrees = 90;
        } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
            degrees = 180;
        } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
            degrees = 270;
        } else {
            return bitmap;
        }

        Matrix matrix = new Matrix();
        matrix.postRotate(degrees);
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix,
                true);
    }
}
