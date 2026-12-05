package org.banque.soapservice.execption;
import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

@SoapFault(faultCode = FaultCode.CLIENT)
public class BanqueException extends RuntimeException {
    public BanqueException(String message) { super(message); }
}