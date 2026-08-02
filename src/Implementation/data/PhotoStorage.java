package Implementation.data;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/** Copies uploaded candidate photos into a per-user local folder outside the repo. */
public final class PhotoStorage {

    private static final File PHOTOS_DIR = new File(System.getProperty("user.home"), ".nust_voting/photos");

    private PhotoStorage() {
    }

    /**
     * Copies the given image file into the app's photo store and returns the
     * absolute path it was saved under.
     */
    public static String saveCandidatePhoto(File sourceFile) throws IOException {
        if (!PHOTOS_DIR.exists() && !PHOTOS_DIR.mkdirs()) {
            throw new IOException("Could not create photo storage directory: " + PHOTOS_DIR);
        }

        String originalName = sourceFile.getName();
        String extension = "";
        int dot = originalName.lastIndexOf('.');
        if (dot >= 0) {
            extension = originalName.substring(dot);
        }

        File dest = new File(PHOTOS_DIR, UUID.randomUUID() + extension);
        Files.copy(sourceFile.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return dest.getAbsolutePath();
    }
}
