package io.github.limuqy.easyweb.core.config;

import io.github.limuqy.easyweb.core.util.StringUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Getter
@Setter
public class RowIdProperties {
    private String secret = "";
    private Boolean decryptNumber = false;

    /**
     * 校验密钥是否已配置。
     * 由 EasyWebAutoConfiguration 在初始化时调用。
     */
    public void validate() {
        if (StringUtil.isEmpty(secret)) {
            log.warn("easy-web.row-id.secret 未配置，RowId 加密已禁用。"
                    + "生产环境请配置 easy-web.row-id.secret 以启用 ID 加密保护。"
                    + "示例: easy-web.row-id.secret=your-aes-secret");
        } else {
            log.info("RowId 加密已启用，密钥长度: {} 字符 (隐藏了实际值)", secret.length());
        }
    }
}