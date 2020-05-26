package com.gizwits.lease.device.cabinet2.protocol;

import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.device.cabinet2.protocol
 * @Author: Micheal.chen
 * @CreateTime: 2019-05-21 11:32
 * @Description: ${Description}
 */
@Data
public class SendCabinetEvent extends ApplicationEvent {

    CabinetAndrProtocol cabinetAndrProtocol;


    public SendCabinetEvent(Object source) {
        super(source);

    }


}