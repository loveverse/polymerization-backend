package com.lunara.boot.file.dto;

import lombok.Getter;

/**
 * description
 *
 * @author shuangfei.zhu@hand-china.com 2020/09/11 14:11
 */
@Getter
public class Customization {

    private String logoImage;
    private String logoLink;
    private String preloaderLogoImage;

    public Customization setLogoImage(String logoImage) {
        this.logoImage = logoImage;
        return this;
    }

    public Customization setLogoLink(String logoLink) {
        this.logoLink = logoLink;
        return this;
    }

    public Customization setPreloaderLogoImage(String preloaderLogoImage) {
        this.preloaderLogoImage = preloaderLogoImage;
        return this;
    }

    @Override
    public String toString() {
        return "Customization{" +
                "logoImage='" + logoImage + '\'' +
                ", logoLink='" + logoLink + '\'' +
                ", preloaderLogoImage='" + preloaderLogoImage + '\'' +
                '}';
    }
}
