package com.mycompany.fixit;

/**
 * Backward-compatible launcher for older IDE run configurations.
 *
 * The former legacy storefront has been consolidated into
 * {@link ProfessionalBrowseFrame}. This class intentionally contains no UI
 * and starts the single supported application flow instead.
 */
@Deprecated
public final class BrowseFrame {
    private BrowseFrame() {
        // Utility launcher; the storefront lives in ProfessionalBrowseFrame.
    }

    public static void main(String[] args) {
        ConnectFrame.main(args);
    }
}
