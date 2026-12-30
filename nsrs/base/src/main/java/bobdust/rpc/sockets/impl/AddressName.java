package bobdust.rpc.sockets.impl;

import bobdust.rpc.sockets.impl.helpers.TcpClientHelper;

public final class AddressName {
    private final String hostOrIp;

    public AddressName(String hostOrIp) {
        this.hostOrIp = hostOrIp;
    }

    public String hostOrIp() {
        return hostOrIp;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        AddressName other = (AddressName) obj;
        return hostOrIp.trim().equalsIgnoreCase(other.hostOrIp.trim())
                || TcpClientHelper.isSameDestination(hostOrIp, other.hostOrIp);
    }

    @Override
    public int hashCode() {
        return hostOrIp == null ? 0 : hostOrIp.toLowerCase().hashCode();
    }
}
