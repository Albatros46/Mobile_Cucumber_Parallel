package com.servet.mobilebdd.pages;

import com.servet.mobilebdd.driver.DriverFactory;

/** Resource id prefix of My Demo App; annotations need compile-time constants. */
final class AndroidIds {

    static final String PREFIX = DriverFactory.APP_PACKAGE + ":id/";

    private AndroidIds() {
    }
}
