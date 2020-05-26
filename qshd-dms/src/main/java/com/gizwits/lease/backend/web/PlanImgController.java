package com.gizwits.lease.backend.web;

import com.gizwits.boot.annotation.SysConfig;
import com.gizwits.boot.base.BaseController;
import com.gizwits.boot.base.Constants;
import com.gizwits.boot.base.RequestObject;
import com.gizwits.boot.base.ResponseObject;
import com.gizwits.boot.utils.SysConfigUtils;
import com.gizwits.lease.config.CommonSystemConfig;
import com.gizwits.lease.dms.device.dto.PlanImgDto;
import com.gizwits.lease.dms.device.entity.DmsPlan;
import com.gizwits.lease.dms.device.entity.DmsPlanImg;
import com.gizwits.lease.dms.service.IDmsPlanImgService;
import com.gizwits.lease.enums.DmsImgType;
import com.gizwits.lease.enums.IsTrueEnum;
import com.gizwits.lease.util.FileUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.Date;

/**
 * 采购计划图片上传
 */
@RestController
@RequestMapping("/dms/backend/planImg")
@EnableSwagger2
@Api(description = "管理后台-采购计划上传下载图片接口")
public class PlanImgController extends BaseController {

    private final ResourceLoader resourceLoader;

    @Autowired
    public PlanImgController(ResourceLoader resourceLoader) {
        this.resourceLoader = resourceLoader;
    }

    @Autowired
    private IDmsPlanImgService dmsPlanImgService;


//    /**
//     * 跳转到文件上传页面
//     * @return
//     */
//    @RequestMapping("test")
//    public String toUpload(){
//        return "test";
//    }

    /**
     *
     * @param file 要上传的文件
     * @return
     */
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "图片上传", notes = "图片上传", consumes = "application/json")
    @RequestMapping(value = "/fileUpload" ,method = RequestMethod.POST)
    public ResponseObject<DmsPlanImg> upload(@RequestParam("fileName") MultipartFile file,
                                 @RequestParam(value = "planId",required = true)Integer planId,
                                 @RequestParam(value = "type",required = true)Integer type,
                                 HttpServletRequest request){
        // 要上传的目标文件存放路径
//        String localPath = "D:/Develop/Files/Photos";

        String localPath = SysConfigUtils.get(CommonSystemConfig.class).getImgPath();
        // 上传成功或者失败的提示
        Boolean falg = false;
        String visit = FileUtils.upload(file, localPath, file.getOriginalFilename());
        if (visit != null){
            falg = true;
        }


        // 显示图片
//        map.put("msg", msg);
//        map.put("fileName", file.getOriginalFilename());
        //如果上传成功 保存到数据库
        DmsPlanImg planImg = new DmsPlanImg();
        if(falg){
            planImg.setCtime(new Date());
            planImg.setIsDeleted(IsTrueEnum.FALSE.getCode());
            StringBuffer url = request.getRequestURL();
            String tempContextUrl = url.delete(url.length() - request.getRequestURI().length(), url.length()).append("/").toString();
            planImg.setPath(tempContextUrl+SysConfigUtils.get(CommonSystemConfig.class).getImgVisitPath()+visit);
            planImg.setPlanId(planId);
            planImg.setType(type);
            dmsPlanImgService.insert(planImg);
        }
        return success(planImg);
    }

    /**
     * 显示单张图片
     * @return
     */
    @ApiImplicitParam(paramType = "header", name = Constants.TOKEN_HEADER_NAME ,dataType = "String")
    @ApiOperation(value = "逻辑删除图片", notes = "逻辑删除图片", consumes = "application/json")
    @RequestMapping(value = "/updateStatus" ,method = RequestMethod.POST)
    public ResponseObject updateStatus(@RequestBody @Valid RequestObject<PlanImgDto> requestObject){
        PlanImgDto planImgDto = requestObject.getData();
        DmsPlanImg dmsPlanImg = dmsPlanImgService.selectById(planImgDto.getImgId());
        dmsPlanImg.setIsDeleted(IsTrueEnum.TRUE.getCode());
        return success(dmsPlanImgService.updateById(dmsPlanImg));
    }
}
