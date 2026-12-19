package netmonitor.server;

import java.net.InetAddress;

public class ClientInfo {
    private final InetAddress address;
    private final int udpPort;


    public ClientInfo(InetAddress address, int udpPort) {
        this.address = address;
        this.udpPort = udpPort;
    }


    public InetAddress getAddress() {
        return address;
    }


    public int getUdpPort() {
        return udpPort;
    }

    
    public String getIp() {
        return address.getHostAddress();
    }


    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((address == null) ? 0 : address.hashCode());
        result = prime * result + udpPort;
        return result;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        ClientInfo other = (ClientInfo) obj;
        if (address == null) {
            if (other.address != null)
                return false;
        } else if (!address.equals(other.address))
            return false;
        if (udpPort != other.udpPort)
            return false;
        return true;
    }

    
}
