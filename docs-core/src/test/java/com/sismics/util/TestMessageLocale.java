package com.sismics.util;
import java.util.Locale;
import org.junit.Test;
import org.junit.Assert;
public class TestMessageLocale {
    private static final String KEY = "email.template.password_recovery.subject";
    @Test public void englishDoesNotFallBackToChineseHost() {
        Locale old=Locale.getDefault();
        try { Locale.setDefault(Locale.SIMPLIFIED_CHINESE);
            Assert.assertEquals("Please reset your password",MessageUtil.getMessage(Locale.ENGLISH,KEY));
            Assert.assertEquals("Please reset your password",MessageUtil.getMessage(Locale.ENGLISH).getString(KEY));
        } finally { Locale.setDefault(old); }
    }
    @Test public void unknownLocaleUsesBaseBundleRatherThanHost() {
        Locale old=Locale.getDefault();
        try { Locale.setDefault(Locale.GERMAN);
            Assert.assertEquals("Please reset your password",MessageUtil.getMessage(new Locale("zz","ZZ"),KEY));
        } finally { Locale.setDefault(old); }
    }
    @Test public void explicitlySelectedChineseStillWorks() {
        Assert.assertTrue(MessageUtil.getMessage(Locale.SIMPLIFIED_CHINESE,KEY).contains("密码"));
    }
    @Test public void missingKeyAndMessageArgumentsRemainSupported() {
        Assert.assertEquals("**missing.course.key**",MessageUtil.getMessage(Locale.ENGLISH,"missing.course.key"));
        Assert.assertEquals("Hello Student.",MessageUtil.getMessage(Locale.ENGLISH,"email.template.password_recovery.hello","Student"));
    }
}
