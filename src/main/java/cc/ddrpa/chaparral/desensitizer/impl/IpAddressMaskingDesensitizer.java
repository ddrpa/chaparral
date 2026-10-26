package cc.ddrpa.chaparral.desensitizer.impl;

import cc.ddrpa.chaparral.desensitizer.IDesensitizer;

import java.util.Objects;

import static cc.ddrpa.chaparral.Constant.EMPTY;

public class IpAddressMaskingDesensitizer implements IDesensitizer<String> {

    private static final int IPV6_HEXTET_COUNT = 8;

    @Override
    public String desensitize(String s) {
        if (Objects.isNull(s) || s.trim().isEmpty()) {
            return EMPTY;
        }
        String ip = literal(s.trim());
        if (ip.isEmpty()) {
            return EMPTY;
        }
        if (isIPv4(ip)) {
            return maskIPv4(ip);
        }
        String[] hextets = parseIPv6(ip);
        if (hextets == null) {
            return EMPTY;
        }
        return hextets[0] + ":" + hextets[1] + ":" + hextets[2] + ":" + hextets[3] + ":*:*:*:*";
    }

    private static String literal(String s) {
        if (s.length() >= 2 && s.charAt(0) == '[' && s.charAt(s.length() - 1) == ']') {
            s = s.substring(1, s.length() - 1);
        }
        int zone = s.indexOf('%');
        if (zone >= 0) {
            s = s.substring(0, zone);
        }
        return s;
    }

    private static String maskIPv4(String ip) {
        int firstDot = ip.indexOf('.');
        int secondDot = ip.indexOf('.', firstDot + 1);
        return ip.substring(0, secondDot) + ".*.*";
    }

    private static boolean isIPv4(String ip) {
        int dots = 0;
        int start = 0;
        for (int i = 0; i <= ip.length(); i++) {
            if (i != ip.length() && ip.charAt(i) != '.') {
                continue;
            }
            int length = i - start;
            if (length < 1 || length > 3) {
                return false;
            }
            int value = 0;
            for (int j = start; j < i; j++) {
                char c = ip.charAt(j);
                if (c < '0' || c > '9') {
                    return false;
                }
                value = value * 10 + (c - '0');
            }
            if (value > 255) {
                return false;
            }
            if (i == ip.length()) {
                return dots == 3;
            }
            dots++;
            start = i + 1;
        }
        return false;
    }

    private static String[] parseIPv6(String ip) {
        int compression = ip.indexOf("::");
        if (compression >= 0 && ip.indexOf("::", compression + 2) >= 0) {
            return null;
        }
        String left;
        String right;
        boolean compressed;
        if (compression >= 0) {
            left = ip.substring(0, compression);
            right = ip.substring(compression + 2);
            compressed = true;
        } else {
            left = ip;
            right = null;
            compressed = false;
        }
        String[] leftGroups = parseHextets(left, !compressed);
        String[] rightGroups = right == null ? new String[0] : parseHextets(right, true);
        if (leftGroups == null || rightGroups == null) {
            return null;
        }
        int total = leftGroups.length + rightGroups.length;
        if (compressed) {
            if (total >= IPV6_HEXTET_COUNT) {
                return null;
            }
        } else if (total != IPV6_HEXTET_COUNT) {
            return null;
        }
        String[] full = new String[IPV6_HEXTET_COUNT];
        System.arraycopy(leftGroups, 0, full, 0, leftGroups.length);
        int zeros = IPV6_HEXTET_COUNT - total;
        for (int i = 0; i < zeros; i++) {
            full[leftGroups.length + i] = "0";
        }
        System.arraycopy(rightGroups, 0, full, leftGroups.length + zeros, rightGroups.length);
        return full;
    }

    /**
     * 尾部点分 IPv4 表示最后 32 位，计为两个 16 位组。
     */
    private static String[] parseHextets(String part, boolean allowTrailingIPv4) {
        if (part.isEmpty()) {
            return new String[0];
        }
        if (part.charAt(0) == ':' || part.charAt(part.length() - 1) == ':') {
            return null;
        }
        String[] tokens = part.split(":", -1);
        String last = tokens[tokens.length - 1];
        if (last.indexOf('.') >= 0) {
            if (!allowTrailingIPv4 || !isIPv4(last)) {
                return null;
            }
            String[] groups = new String[tokens.length + 1];
            for (int i = 0; i < tokens.length - 1; i++) {
                if (!isHextet(tokens[i])) {
                    return null;
                }
                groups[i] = tokens[i];
            }
            groups[tokens.length - 1] = "0";
            groups[tokens.length] = "0";
            return groups;
        }
        for (int i = 0; i < tokens.length; i++) {
            if (!isHextet(tokens[i])) {
                return null;
            }
        }
        return tokens;
    }

    private static boolean isHextet(String token) {
        int length = token.length();
        if (length < 1 || length > 4) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            char c = token.charAt(i);
            boolean hex = (c >= '0' && c <= '9')
                    || (c >= 'a' && c <= 'f')
                    || (c >= 'A' && c <= 'F');
            if (!hex) {
                return false;
            }
        }
        return true;
    }
}
