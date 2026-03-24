package com.vmp.bms.modules.admin.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.admin.service.BmsService;
import com.vmp.bms.security.user.SecurityUser;
import com.vmp.bms.security.user.UserDetail;
import com.vmp.bms.utils.ResultDTO;
import com.vmp.bms.utils.ResultInfoDTO;
import com.vmp.bms.utils.ResultListDTO;
import com.vmp.bms.utils.StringTools;
import com.vmp.bms.utils.admin.*;
import com.imp.micro.service.admin.AdminGrpc;
import com.imp.micro.service.admin.UpdateConfigurationStatusReq;
import com.imp.micro.service.admin.UpdateConfigurationStatusResp;
import com.imp.micro.service.ums.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;
import java.util.Optional;

@Api(tags = "组团后台管理接口,Admin")
@RestController
public class AdminController {
    @GrpcClient("vmp-bms")
    AdminGrpc.AdminBlockingStub adminBlockingStub;
    @GrpcClient("vmp-ums")
    UmsGrpc.UmsBlockingStub umsBlockingStub;
    @Resource
    BmsService bmsService;

    @ApiOperation("活动主表暂停和删除")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/team/up/main/update/status"})
    public ResultDTO teamUpMainUpdateStatus(@RequestBody Optional<ImpConfigurationUpdateStatus> configuration,@RequestHeader("createUserId") String createUserId){
        ResultDTO resultDTO = new ResultDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        if(configuration.isPresent()){
            ImpConfigurationUpdateStatus conf = configuration.get();
            //获取到的json数据
            UpdateConfigurationStatusReq.Builder req = UpdateConfigurationStatusReq.newBuilder();
            req.setImpId(conf.getId());
            req.setType(conf.getType());
            UpdateConfigurationStatusResp re = adminBlockingStub.updateConfigurationStatus(req.build());
            if(re.getCode() != 0){
                resultDTO.setCode("B0001");
                resultDTO.setMsg(re.getMsg());
            }
        } else {
            resultDTO.setCode("B0001");
            resultDTO.setMsg("参数为空");
        }
        return resultDTO;
    }

    @ApiOperation("活动主表新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/up/main/add"})
    public ResultInfoDTO teamUpHandler(@RequestBody Optional<ImpActivityBackendConfigurationDTO> configuration) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            UserDetail user = SecurityUser.getUser();
            long cuId = user.getId();
            String rq = user.getUsername();
            if (configuration.isPresent()) {
                ImpActivityBackendConfigurationDTO conf = configuration.get();
                if(!StringTools.isNullOrBlank(rq)){
                    conf.setRq(rq);
                }
                JSONObject obj = bmsService.teamUpMainAdd(cuId, conf);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("活动子表新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/up/detail/add"})
    public ResultInfoDTO teamUpDetailAdd(@RequestBody Optional<ImpActivityBackendConfigurationDetailDTO> detail) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (detail.isPresent()) {
                ImpActivityBackendConfigurationDetailDTO det = detail.get();
                JSONObject obj = bmsService.teamUpDetailAdd(det);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("活动H5新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/up/h5/add"})
    public ResultInfoDTO teamUpH5Add(@RequestBody Optional<ImpActivityH5ConfigurationDTO> h5Configuration) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (h5Configuration.isPresent()) {
                ImpActivityH5ConfigurationDTO h5 = h5Configuration.get();
                JSONObject obj = bmsService.teamUpH5Add(h5);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("活动列表")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/list"})
    public ResultListDTO teamUpList(@RequestParam(name = "title", required = false) String title,
                                    @RequestParam(name = "startTime", required = false) String start,
                                    @RequestParam(name = "endTime", required = false) String end,
                                    @RequestParam(name = "status", required = false) Integer state,
                                    @RequestParam(name = "type", required = false) Integer type,
                                    @RequestParam("pageSize") int pageSize,
                                    @RequestParam("pageIndex") int pageIndex) {
        ResultListDTO resultListDTO = new ResultListDTO();
        resultListDTO.setCode("00000");
        resultListDTO.setMsg("操作成功");
        try {
            TeamUpListBo req = new TeamUpListBo();
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);

            long cuId = SecurityUser.getUser().getId();
            System.out.println("1. cuId初始值: " + cuId);

//            TeamUpListBo req = new TeamUpListBo();
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);

            System.out.println("2. 设置createUserId前: " + cuId);
            req.setCreateUserId(cuId);
            System.out.println("3. 设置createUserId后: " + cuId);
            System.out.println("4. req中的createUserId: " + req.getCreateUserId());


            if(title != null){
                req.setTitle(title);
            }
            if(type==null){//不填默认就是组团
                type = 1;
            }
            req.setType(type);
            if(start!=null){
                req.setStartTime(start);
            }
            if(end != null){
                req.setEndTime(end);
            }
            if(state != null){
                req.setStatus(state);
            }

            System.out.println("5. 调用bmsService前: " + cuId);
            System.out.println("6. 调用bmsService前req中的createUserId: " + req.getCreateUserId());

            JSONObject obj = bmsService.teamUpList(req);
            resultListDTO.setPages(obj.getIntValue("pages"));
            resultListDTO.setTotal(obj.getIntValue("total"));
            resultListDTO.setPageSize(obj.getIntValue("pageSize"));
            resultListDTO.setPageNum(obj.getIntValue("pageNum"));
            resultListDTO.setData(obj.getJSONArray("data"));
        } catch (Exception e) {
            resultListDTO.setCode("B0001");
            resultListDTO.setMsg(e.getMessage());
        }
        return resultListDTO;
    }

    @ApiOperation("活动主表内容")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/main/info"})
    public ResultInfoDTO teamUpMainInfo(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                UserDetail user = SecurityUser.getUser();
                System.out.println("teamUpList - UserDetail: " + user);
                System.out.println("teamUpList - Subject: " + SecurityUser.getSubject());
                long cuId = user.getId();
                System.out.println("teamUpList - cuId: " + cuId + ", type: " + ((Object)cuId).getClass().getSimpleName());

                JSONObject obj = bmsService.teamUpMainInfo(impId, cuId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("活动子表内容")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/detail/info"})
    public ResultInfoDTO teamUpDetailInfo(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamUpDetailInfo(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("活动H5配置内容")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/h5/info"})
    public ResultInfoDTO teamUpH5Info(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamUpH5Info(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("商品设置")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/buy/detail/prize/add"})
    public ResultInfoDTO teamPromoterPrizeAdd(@RequestBody List<ImpActivityBackendConfigurationPrizeDTO> detList) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (!detList.isEmpty()) {
                List<JSONObject> objList = bmsService.teamPromoterPrizeAdd(detList);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("报表数据:团长订单列表")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/leader/list"})
    public ResultInfoDTO teamUpList(@RequestParam(name = "nickname", required = false) String nickname,
                                    @RequestParam(name = "phone", required = false) String phone,
                                    @RequestParam(name = "agentCode", required = false) String agentCode,
                                    @RequestParam(name = "status", required = false) Integer status,
                                    @RequestParam(name = "activityUserId", required = false) Integer activityUserId,
                                    @RequestParam(name = "orderNo", required = false) String orderNo,
                                    @RequestParam(name = "startTime", required = false) String startTime,
                                    @RequestParam(name = "endTime", required = false) String endTime,
                                    @RequestParam(name = "impId") Integer impId,
                                    @RequestParam("pageSize") int pageSize,
                                    @RequestParam("pageIndex") int pageIndex) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            TeamUpOrderListBo req = new TeamUpOrderListBo();
            if (!StringTools.isNullOrBlank(nickname)) {
                req.setNickname(nickname);
            }

            if (!StringTools.isNullOrBlank(phone)) {
                req.setPhone(phone);
            }

            if (!StringTools.isNullOrBlank(agentCode)) {
                req.setAgentCode(agentCode);
            }
            if (status != null) {
                req.setStatus(status);
            }
            if (!StringTools.isNullOrBlank(orderNo)) {
                req.setOrderNo(orderNo);
            }

            if (!StringTools.isNullOrBlank(startTime)) {
                req.setStartTime(startTime);
            }
            if (!StringTools.isNullOrBlank(endTime)) {
                req.setEndTime(endTime);
            }
            if (activityUserId!=null) {
                req.setActivityUserId(activityUserId);
            }
            req.setImpId(impId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = bmsService.teamUpLeaderList(req);
            infoDTO.setData(obj);
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("报表数据:团长订单详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/leader/detail"})
    public ResultInfoDTO teamUpList(@RequestParam(name = "orderId") Integer orderId,
                                    @RequestParam("pageSize") int pageSize,
                                    @RequestParam("pageIndex") int pageIndex) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            TeamUpOrderDetailBo req = new TeamUpOrderDetailBo();
            req.setOrderId(orderId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = bmsService.teamUpLeaderDetail(req);
            infoDTO.setData(obj);
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("报表数据:团员订单列表")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/member/list"})
    public ResultInfoDTO teamUpList(@RequestParam(name = "nickname", required = false) String nickname,
                                    @RequestParam(name = "phone", required = false) String phone,
                                    @RequestParam(name = "sharePhone", required = false) String sharePhone,
                                    @RequestParam(name = "agentCode", required = false) String agentCode,
                                    @RequestParam(name = "status", required = false) Integer status,
                                    @RequestParam(name = "orderNo", required = false) String orderNo,
                                    @RequestParam(name = "startTime", required = false) String startTime,
                                    @RequestParam(name = "endTime", required = false) String endTime,
                                    @RequestParam(name = "impId", required = false) Integer impId,
                                    @RequestParam("pageSize") int pageSize,
                                    @RequestParam("pageIndex") int pageIndex) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            TeamUpOrderListBo req = new TeamUpOrderListBo();
            if (!StringTools.isNullOrBlank(nickname)) {
                req.setNickname(nickname);
            }
            if (!StringTools.isNullOrBlank(phone)) {
                req.setPhone(phone);
            }
            if (!StringTools.isNullOrBlank(sharePhone)) {
                req.setSharePhone(sharePhone);
            }
            if (!StringTools.isNullOrBlank(agentCode)) {
                req.setAgentCode(agentCode);
            }

            if (status != null) {
                req.setStatus(status);
            }
            if (!StringTools.isNullOrBlank(orderNo)) {
                req.setOrderNo(orderNo);
            }

            if (!StringTools.isNullOrBlank(startTime)) {
                req.setStartTime(startTime);
            }
            if (!StringTools.isNullOrBlank(endTime)) {
                req.setEndTime(endTime);
            }
            req.setImpId(impId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = bmsService.teamUpMemberList(req);
            infoDTO.setData(obj);
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("报表数据:奖品列表")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/product/list"})
    public ResultInfoDTO teamUpPoruductList(@RequestParam(name = "productName", required = false) String productName,
                                    @RequestParam(name = "phone", required = false) String phone,
                                    @RequestParam(name = "agentCode", required = false) String agentCode,
                                    @RequestParam(name = "status", required = false) Integer status,
                                    @RequestParam(name = "orderNo", required = false) String orderNo,
                                    @RequestParam(name = "startTime", required = false) String startTime,
                                    @RequestParam(name = "endTime", required = false) String endTime,
                                    @RequestParam(name = "impId") Integer impId,
                                    @RequestParam("pageSize") int pageSize,
                                    @RequestParam("pageIndex") int pageIndex) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            TeamUpOrderListBo req = new TeamUpOrderListBo();
            if (!StringTools.isNullOrBlank(productName)) {
                req.setProductName(productName);
            }

            if (!StringTools.isNullOrBlank(phone)) {
                req.setPhone(phone);
            }

            if (!StringTools.isNullOrBlank(agentCode)) {
                req.setAgentCode(agentCode);
            }
            if (status != null) {
                req.setStatus(status);
            }
            if (!StringTools.isNullOrBlank(orderNo)) {
                req.setOrderNo(orderNo);
            }

            if (!StringTools.isNullOrBlank(startTime)) {
                req.setStartTime(startTime);
            }
            if (!StringTools.isNullOrBlank(endTime)) {
                req.setEndTime(endTime);
            }
            req.setImpId(impId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = bmsService.teamUpProductList(req);
            infoDTO.setData(obj);
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }
    /**
     * @param exchangeStatus 兑换状态可选
     * Common values might include:
     * 0: Pending
     * 1: 未兑换
     * 2: 已兑换
     * @param exchangeNo 兑换码，对应供应商订单编号
     * @param productType 商品类型
     * 0: 全部
     * 1: 实物
     * 2: 虚拟
     */
    @ApiOperation("报表数据:拼团日志")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/up/type/2/product/list"})
    public ResultInfoDTO teamUpProductType2List(@RequestParam(name = "productName", required = false) String productName,
                                                 @RequestParam(name = "nickname", required = false) String nickname,
                                            @RequestParam(name = "phone", required = false) String phone,
                                            @RequestParam(name = "agentCode", required = false) String agentCode,
                                            @RequestParam(name = "status", required = false) Integer status,
                                            @RequestParam(name = "orderNo", required = false) String orderNo,
                                            @RequestParam(name = "startTime", required = false) String startTime,
                                            @RequestParam(name = "writeOffStatus", required = false) Integer writeOffStatus,
                                            @RequestParam(name = "productType", required = false) Integer productType,
                                            @RequestParam(name = "exchangeStatus", required = false) Integer exchangeStatus,
                                            @RequestParam(name = "exchangeNo", required = false) String exchangeNo,
                                            @RequestParam(name = "endTime", required = false) String endTime,
                                            @RequestParam(name = "impId") Integer impId,
                                            @RequestParam("pageSize") int pageSize,
                                            @RequestParam("pageIndex") int pageIndex) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            TeamUpOrderListBo req = new TeamUpOrderListBo();
            if (!StringTools.isNullOrBlank(productName)) {
                req.setProductName(productName);
            }

            if (!StringTools.isNullOrBlank(nickname)) {
                req.setNickname(nickname);
            }

            if (!StringTools.isNullOrBlank(phone)) {
                req.setPhone(phone);
            }

            if (!StringTools.isNullOrBlank(agentCode)) {
                req.setAgentCode(agentCode);
            }
            if (status != null) {
                req.setStatus(status);
            }
            if (!StringTools.isNullOrBlank(orderNo)) {
                req.setOrderNo(orderNo);
            }

            if (!StringTools.isNullOrBlank(startTime)) {
                req.setStartTime(startTime);
            }
            if (!StringTools.isNullOrBlank(endTime)) {
                req.setEndTime(endTime);
            }
            if(writeOffStatus!=null){
                req.setWriteOffStatus(writeOffStatus);
            }
            if(exchangeStatus!=null){
                req.setExchangeStatus(exchangeStatus);
            }
            if(!StringTools.isNullOrBlank(exchangeNo)){
                req.setExchangeNo(exchangeNo);
            }
            if(productType!=null){
                req.setProductType(productType);
            }
            req.setImpId(impId);
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            JSONObject obj = bmsService.teamUpProductType2List(req);
            infoDTO.setData(obj);
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("商品详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/buy/detail/prize/list"})
    public ResultInfoDTO teamPromoterPrizeList(@RequestParam(name = "impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamBuyPrizeInfo(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("拼团活动子表新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/buy/detail/add"})
    public ResultInfoDTO teamBuyDetailAdd(@RequestBody Optional<ImpActivityBackendConfigurationDetailDTO> detail) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (detail.isPresent()) {
                ImpActivityBackendConfigurationDetailDTO det = detail.get();
                JSONObject obj = bmsService.teamBuyDetailAdd(det);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }
    @ApiOperation("拼团活动H5新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/buy/h5/add"})
    public ResultInfoDTO teamBuyH5Add(@RequestBody Optional<ImpActivityH5ConfigurationDTO> h5Configuration) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (h5Configuration.isPresent()) {
                ImpActivityH5ConfigurationDTO h5 = h5Configuration.get();
                JSONObject obj = bmsService.teamBuyH5Add(h5);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }


    @ApiOperation("拼团活动H5详情新增(包含好友、分享)")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/buy/h5/detail/add"})
    public ResultInfoDTO teamBuyH5DetailAdd(@RequestBody Optional<ImpActivityH5ConfigurationDetailDTO> h5ConfigurationDetail) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (h5ConfigurationDetail.isPresent()) {
                ImpActivityH5ConfigurationDetailDTO det = h5ConfigurationDetail.get();
                JSONObject obj = bmsService.teamBuyH5DetailAdd(det);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("拼团活动H5详情(包含好友、分享)")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/buy/h5/detail/info"})
    public ResultInfoDTO teamBuyH5DetailInfo(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamBuyH5DetailInfo(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResultInfoDTO handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        String parameterName = ex.getParameterName();
        String parameterType = ex.getParameterType();
        String errorMessage = String.format("必填参数:'%s'缺失,类型:%s.", parameterName, parameterType);
        //这里可以添加日志记录。
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("B0001");
        resultDTO.setMsg(ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorMessage).getBody());
        return resultDTO;
    }

    @ApiOperation("定时抽奖-子表新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/timed/detail/add"})
    public ResultInfoDTO teamTimedDetailAdd(@RequestBody Optional<ImpActivityBackendConfigurationDetailDTO> detail) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (detail.isPresent()) {
                ImpActivityBackendConfigurationDetailDTO det = detail.get();
                JSONObject obj = bmsService.teamTimedDetailAdd(det);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }


    @ApiOperation("定时抽奖-子表详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/timed/detail/info"})
    public ResultInfoDTO teamTimedDetailInfo(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamTimedDetailInfo(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }
    @ApiOperation("定时抽奖-商品设置")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/timed/prize/add"})
    public ResultInfoDTO teamTimedPrizeAdd(@RequestBody List<ImpActivityBackendConfigurationPrizeDTO> detList) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (!detList.isEmpty()) {
                List<JSONObject> objList = bmsService.teamTimedPrizeAdd(detList);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("定时抽奖-商品详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/timed/detail/prize/list"})
    public ResultInfoDTO teamTimedPrizeList(@RequestParam(name = "impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamTimedPrizeInfo(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("定时抽奖-H5新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/timed/h5/add"})
    public ResultInfoDTO teamTimedH5Add(@RequestBody Optional<ImpActivityH5ConfigurationDTO> h5Configuration) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (h5Configuration.isPresent()) {
                ImpActivityH5ConfigurationDTO h5 = h5Configuration.get();
                JSONObject obj = bmsService.teamTimedH5Add(h5);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("定时抽奖-H5详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/timed/h5/info"})
    public ResultInfoDTO teamTimedH5Info(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamTimedH5Info(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("定时抽奖-H5定时抽奖新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/timed/h5/draw/add"})
    public ResultInfoDTO teamTimedH5DrawAdd(@RequestBody Optional<ImpActivityH5DrawConfigurationDTO> h5DrawConfiguration) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (h5DrawConfiguration.isPresent()) {
                ImpActivityH5DrawConfigurationDTO h5 = h5DrawConfiguration.get();
                JSONObject obj = bmsService.teamTimedH5DrawAdd(h5);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("定时抽奖-H5定时抽奖详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/timed/h5/draw/info"})
    public ResultInfoDTO teamTimedH5DrawInfo(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamTimedH5DrawInfo(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("健步走-子表新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/sign/detail/add"})
    public ResultInfoDTO teamSignDetailAdd(@RequestBody Optional<ImpActivityBackendConfigurationDetailDTO> detail) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (detail.isPresent()) {
                ImpActivityBackendConfigurationDetailDTO det = detail.get();
                JSONObject obj = bmsService.teamSignDetailAdd(det);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("健步走-子表详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/sign/detail/info"})
    public ResultInfoDTO teamSignDetailInfo(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamSignDetailInfo(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("健步走-商品列表")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/prize/list"})
    public ResultListDTO teamPrizeList(@RequestParam(name = "impId", required = false) Long impId,
                                       @RequestParam(name = "name", required = false) String name,
                                    @RequestParam(name = "prizeType", required = false) Integer prizeType,
                                       @RequestParam(name = "listType", required = false) Integer listType,
                                    @RequestParam("pageSize") int pageSize,
                                    @RequestParam("pageIndex") int pageIndex) {
        ResultListDTO resultListDTO = new ResultListDTO();
        resultListDTO.setCode("00000");
        resultListDTO.setMsg("操作成功");
        try {
            TeamPrizeListBo req = new TeamPrizeListBo();
            req.setPageIndex(pageIndex);
            req.setPageSize(pageSize);
            req.setPrizeType(prizeType);
            req.setListType(listType);
            if (impId == null) {
                resultListDTO.setCode("B0001");
                resultListDTO.setMsg("impId 参数缺失");
                return resultListDTO;
            }
            req.setImpId(impId);

            if (!StringTools.isNullOrBlank(name)) {
                req.setName(name);
            }

            JSONObject obj = bmsService.teamPrizeList(req);
            resultListDTO.setPages(obj.getIntValue("pages"));
            resultListDTO.setTotal(obj.getIntValue("total"));
            resultListDTO.setPageSize(obj.getIntValue("pageSize"));
            resultListDTO.setPageNum(obj.getIntValue("pageNum"));
            resultListDTO.setData(obj.getJSONArray("data"));
        } catch (Exception e) {
            resultListDTO.setCode("B0001");
            resultListDTO.setMsg(e.getMessage());
        }
        return resultListDTO;
    }

    @ApiOperation("健步走-商品设置")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/sign/prize/add"})
    public ResultInfoDTO teamSignPrizeAdd(@RequestBody ImpActivityBackendConfigurationPrizeDTO det) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (det != null) {
                JSONObject obj = bmsService.teamSignPrizeAdd(det);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("健步走-商品删除")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/sign/prize/delete"})
    public ResultInfoDTO teamSignPrizeDelete(@RequestBody ImpActivityBackendConfigurationPrizeDTO det) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (det.getId() > 0) {
                JSONObject obj = bmsService.teamSignPrizeDelete(det.getId());
                resultDTO.setData(obj);
            } else {
                throw new Exception("商品id缺失或无效");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("健步走-AJAX获取商品列表")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/ajax/prize/list"})
    public ResultInfoDTO teamAjaxPrizeList(@RequestParam(name = "impId") Long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId != null && impId > 0) {
                JSONObject obj = bmsService.teamAjaxPrizeList(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失或无效");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("健步走-H5主页新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/sign/h5/add"})
    public ResultInfoDTO teamSignH5Add(@RequestBody Optional<ImpActivityH5ConfigurationDTO> h5Configuration) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (h5Configuration.isPresent()) {
                ImpActivityH5ConfigurationDTO h5 = h5Configuration.get();
                JSONObject obj = bmsService.teamSignH5Add(h5);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("健步走-H5主页详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/sign/h5/info"})
    public ResultInfoDTO teamSignH5Info(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamSignH5Info(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("健步走-H5详情页新增")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST, value = {"/team/sign/h5/detail/add"})
    public ResultInfoDTO teamSignH5DetailAdd(@RequestBody Optional<ImpActivityH5SignConfigurationDTO> h5SignConfiguration) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            if (h5SignConfiguration.isPresent()) {
                ImpActivityH5SignConfigurationDTO h5 = h5SignConfiguration.get();
                JSONObject obj = bmsService.teamSignH5DetailAdd(h5);
                resultDTO.setData(obj);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("健步走-H5详情页详情")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/team/sign/h5/detail/info"})
    public ResultInfoDTO teamSignH5DetailInfo(@RequestParam("impId") long impId) {
        ResultInfoDTO infoDTO = new ResultInfoDTO();
        infoDTO.setCode("00000");
        infoDTO.setMsg("操作成功");
        try {
            if (impId > 0) {
                JSONObject obj = bmsService.teamSignH5DetailInfo(impId);
                infoDTO.setData(obj);
            } else {
                throw new Exception("主表id缺失");
            }
        } catch (RuntimeException e) {
            infoDTO.setMsg(e.getMessage());
        } catch (Exception e) {
            infoDTO.setCode("B0001");
            infoDTO.setMsg(e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("健步走-打卡明细")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/user/sign/in/list"})
    public JSONObject userSignInList(
            @RequestParam("impId") long impId,
            @RequestParam(name = "phone",required = false) String phone,
            @RequestParam(name = "agentCode",required = false) String agentCode,
            @RequestParam(name = "startTime",required = false) String startTime,
            @RequestParam(name = "endTime",required = false) String endTime,
            @RequestParam(name = "accountId",required = false) Integer accountId,
            @RequestParam("pageIndex") Integer pageIndex,
            @RequestParam("pageSize") Integer pageSize) {
        JSONObject infoDTO = new JSONObject();
        try {
            GetUserSignInListReq.Builder req = GetUserSignInListReq.newBuilder();
            req.setImpId(impId);
            if(!StringTools.isNullOrBlank(phone)){
                req.setPhone(phone);
            }
            if(!StringTools.isNullOrBlank(agentCode)){
                req.setAgentCode(agentCode);
            }
            if(!StringTools.isNullOrBlank(startTime)){
                req.setStartTime(startTime);
            }
            if(!StringTools.isNullOrBlank(endTime)){
                req.setEndTime(endTime);
            }
            if(pageIndex!=null){
                req.setPageIndex(pageIndex);
            }
            if(pageSize!=null){
                req.setPageSize(pageSize);
            }
            if(accountId!=null){
                req.setAccountId(accountId);
            }
            GetUserSignInListResp.Builder res = umsBlockingStub.getUserSignInList(req.build()).toBuilder();
            if(res.getCode()!=0){
                throw new RuntimeException(res.getMsg());
            }
            String resStr = res.getData();
            infoDTO = JSON.parseObject(resStr);
        } catch (RuntimeException e) {
            infoDTO.put("code","B0001");
            infoDTO.put("msg",e.getMessage());
        } catch (Exception e) {
            infoDTO.put("code","B0001");
            infoDTO.put("msg",e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("健步走-用户账户明细")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET, value = {"/user/account/info/list"})
    public JSONObject userAccountInfoList(
            @RequestParam("impId") long impId,
            @RequestParam(name = "phone",required = false) String phone,
            @RequestParam(name = "agentCode",required = false) String agentCode,
            @RequestParam("pageIndex") Integer pageIndex,
            @RequestParam("pageSize") Integer pageSize) {
        JSONObject infoDTO = new JSONObject();
        try {
            GetUserAccountListReq.Builder req = GetUserAccountListReq.newBuilder();
            req.setImpId(impId);
            if(!StringTools.isNullOrBlank(phone)){
                req.setPhone(phone);
            }
            if(!StringTools.isNullOrBlank(agentCode)){
                req.setAgentCode(agentCode);
            }
            if(pageIndex!=null){
                req.setPageIndex(pageIndex);
            }
            if(pageSize!=null){
                req.setPageSize(pageSize);
            }
            GetUserAccountListResp.Builder res = umsBlockingStub.getUserAccountList(req.build()).toBuilder();
            if(res.getCode()!=0){
                throw new RuntimeException(res.getMsg());
            }
            String resStr = res.getData();
            infoDTO = JSON.parseObject(resStr);
        } catch (RuntimeException e) {
            infoDTO.put("code","B0001");
            infoDTO.put("msg",e.getMessage());
        } catch (Exception e) {
            infoDTO.put("code","B0001");
            infoDTO.put("msg",e.getMessage());
        }
        return infoDTO;
    }

    @ApiOperation("通用图片上传")
    @CrossOrigin(origins = {"*"})
    @PostMapping("/common/upload/image")
    public ResultInfoDTO uploadImage(@RequestParam("file") MultipartFile file) {
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try {
            // 直接调用业务层的封装逻辑
            JSONObject obj = bmsService.uploadImage(file);
            resultDTO.setData(obj);
        } catch (Exception e) {
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }
}