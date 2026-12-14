package utb.fai.soapservice;

import org.springframework.ws.soap.server.endpoint.annotation.FaultCode;
import org.springframework.ws.soap.server.endpoint.annotation.SoapFault;

/**
 * Chyba pozadavku, klientovi se vraci jako SOAP Fault s textem "ERROR: ..."
 */
@SoapFault(faultCode = FaultCode.CLIENT)
public class ServiceFaultException extends RuntimeException {

    public ServiceFaultException(String message) {
        super("ERROR: " + message);
    }

}
