package com.vmp.bms.modules.report.controller;

import com.alibaba.fastjson.JSONObject;
import com.vmp.bms.modules.report.service.AdminReportService;
import com.vmp.bms.utils.ResultInfoDTO;
import com.vmp.bms.utils.ResultListDTO;
import com.vmp.bms.utils.StringTools;
import com.vmp.bms.utils.report.ImpAdminDeptAddDTO;
import com.vmp.bms.utils.report.ImpAdminDeptSearchDTO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Api(tags = "报表后台管理接口,report")
@RestController
public class AdminReportController {
    @Resource
    AdminReportService bmsService;

    @ApiOperation("新增编辑机构")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/admin/user/dept/add"})
    public ResultInfoDTO adminUserDeptAdd(@RequestBody Optional<ImpAdminDeptAddDTO> deptAddDTO, @RequestHeader("createUserId") String createUserId){
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            if(deptAddDTO.isPresent()){
                //编辑还是新增
                ImpAdminDeptAddDTO data = deptAddDTO.get();
                long creator = Long.parseLong(createUserId);
                if(StringTools.isNullOrBlank(data.getName())){
                    throw new Exception("公司名称是必填项!");
                }
                JSONObject o;
                if(data.getId()!=null&&data.getId().size()>0){
                    //编辑,取第一个
                    o = bmsService.adminUserDeptUpdate(data.getId().get(0),creator,data.getName(),data.getRemark(),data.getPid());
                } else {
                    o = bmsService.adminUserDeptAdd(creator,data.getName(),data.getRemark(),data.getPid());
                }
                resultDTO.setData(o);
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("机构状态修改")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/admin/user/dept/status/update"})
    public ResultInfoDTO adminUserDeptStatusUpdate(@RequestBody Optional<ImpAdminDeptAddDTO> deptAddDTO, @RequestHeader("createUserId") String createUserId){
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            if(deptAddDTO.isPresent()){
                //编辑还是新增
                ImpAdminDeptAddDTO data = deptAddDTO.get();
                long creator = Long.parseLong(createUserId);
                JSONObject o;
                List<Long> longList = Arrays.asList(1L, 2L, 3L);
                if(data.getId().size()>0&&StringTools.isLongInList(longList,data.getStatus())){
                    o = bmsService.adminUserDeptUpdateStatus(creator,data.getId(),data.getStatus());
                    resultDTO.setData(o);
                } else if (data.getId().size()<=0){
                    throw new Exception("机构Id是必填项");
                } else if(!StringTools.isLongInList(longList,data.getStatus())) {
                    throw new Exception("状态值非法!");
                }
            } else {
                resultDTO.setCode("B0001");
                resultDTO.setMsg("参数为空");
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("机构查询")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET,value = {"/admin/user/dept/list"})
    public ResultListDTO adminUserDeptList(@RequestParam(name = "no", required = false) String no,
                                           @RequestParam(name = "name", required = false) String name,
                                           @RequestParam(name = "status", required = false) Integer status,
                                           @RequestParam(name = "pid", required = false) Integer pid,
                                           @RequestParam("pageSize") int pageSize,
                                           @RequestParam("pageIndex") int pageIndex,
                                           @RequestHeader("createUserId") String createUserId){
        ResultListDTO resultDTO = new ResultListDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            //编辑还是新增
            ImpAdminDeptSearchDTO data = new ImpAdminDeptSearchDTO();
            if(!StringTools.isNullOrBlank(no)){
                data.setNo(no);
            }
            if(!StringTools.isNullOrBlank(name)){
                data.setName(name);
            }
            if(status!=null){
                data.setStatus(status);
            }
            if(pid!=null){
                data.setPid(pid);
            }
            data.setPageIndex(pageIndex);
            data.setPageSize(pageSize);
            long creator = Long.parseLong(createUserId);
            JSONObject obj;
            List<Long> longList = Arrays.asList(0L,1L, 2L, 3L);
            if(StringTools.isLongInList(longList,data.getStatus())){
                if(pid != null && pid ==0){
                    obj = bmsService.getTopDeptByCreator(creator,pageIndex,pageSize);
                } else {
                    obj = bmsService.adminUserDeptSearch(data.getNo(),data.getName(),data.getStatus(),creator,data.getPid(),data.getPageIndex(),data.getPageSize());
                }
                resultDTO.setPages(obj.getIntValue("pages"));
                resultDTO.setTotal(obj.getIntValue("total"));
                resultDTO.setPageSize(obj.getIntValue("pageSize"));
                resultDTO.setPageNum(obj.getIntValue("pageNum"));
                resultDTO.setData(obj.getJSONArray("data"));
            } else if(!StringTools.isLongInList(longList,data.getStatus())) {
                throw new Exception("状态值非法!");
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("机构状态修改")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET,value = {"/admin/user/dept/list/tree"})
    public ResultInfoDTO adminUserDeptListTree(@RequestParam(name = "no", required = false) String no,
                                               @RequestParam(name = "name", required = false) String name,
                                               @RequestParam(name = "status", required = false) Integer status,
                                               @RequestParam(name = "pid", required = false) Integer pid,
                                               @RequestHeader("createUserId") String createUserId){
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            //编辑还是新增
            ImpAdminDeptSearchDTO data = new ImpAdminDeptSearchDTO();
            if(!StringTools.isNullOrBlank(no)){
                data.setNo(no);
            }
            if(!StringTools.isNullOrBlank(name)){
                data.setName(name);
            }
            if(status!=null){
                data.setStatus(status);
            }
            if(pid!=null){
                data.setPid(pid);
            }
            long creator = Long.parseLong(createUserId);
            List<Long> longList = Arrays.asList(0L,1L, 2L, 3L);
            if(StringTools.isLongInList(longList,data.getStatus())){
                List<Map<String, Object>> o = bmsService.adminUserDeptSearchTree(data.getNo(),data.getName(),data.getStatus(),creator,data.getPid());
                resultDTO.setData(new JSONObject(o.get(0)));
            } else if(!StringTools.isLongInList(longList,data.getStatus())) {
                throw new Exception("状态值非法!");
            }
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("一级机构查询")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.GET,value = {"/admin/user/dept/top/list"})
    public ResultListDTO adminTopDeptList(@RequestHeader("createUserId") String createUserId){
        ResultListDTO resultDTO = new ResultListDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            long creator = Long.parseLong(createUserId);
            JSONObject o = bmsService.getTopDeptByCreator(creator);
            resultDTO.setData(o.getJSONArray("data"));
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
    }

    @ApiOperation("机构校验")
    @CrossOrigin(origins = {"*"})
    @RequestMapping(method = RequestMethod.POST,value = {"/org/check"})
    public ResultInfoDTO checkAgentOrgByTopId(@RequestParam(name = "orgName") String orgName,@RequestParam(name = "topDeptId") String topDeptId){
        ResultInfoDTO resultDTO = new ResultInfoDTO();
        resultDTO.setCode("00000");
        resultDTO.setMsg("操作成功");
        try{
            if(StringTools.isNullOrBlank(orgName)){
                throw new Exception("机构是必填项");
            }
            if(StringTools.isNullOrBlank(topDeptId)){
                throw new Exception("一级机构是必填项");
            }
            long tdi = Long.parseLong(topDeptId);
            JSONObject o = bmsService.isDescendantOfParentByPathUsable(orgName,tdi);
            resultDTO.setData(o);
        }catch (Exception e){
            resultDTO.setCode("B0001");
            resultDTO.setMsg(e.getMessage());
        }
        return resultDTO;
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
}