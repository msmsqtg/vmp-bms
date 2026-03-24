# 报表使用流程
## admin
- 角色管理<br>
-- 新增角色<br> 
-- 菜单授权：用户、角色管理，和报表管理<br>
-- 列表权限管理：选择活动类型和活动，配置机构和报表权限<br>

- 用户管理<br>
-- 新增用户<br>
-- 角色选择之前角色管理新增的数据<br>

# 用户信息获取
- UserDetail user = SecurityUser.getUser();

## 运营
- 角色管理<br>
-- 新增角色 <br>
-- 菜单授权：报表管理<br>
-- 列表权限管理：选择活动类型和活动，配置机构和报表权限<br>

- 用户管理<br>
-- 新增用户<br>
-- 角色选择之前角色管理新增的数据<br>

## 用户
- 登录系统查看报表


# 业务关联
## 邀约端
- 机构管理<br>
-- 新增机构<br>
-- 邀约端关联拼团，跟一级机构<br>
-- 代理人白名单导入，校验机构，数据不存在机构或者机构表中没有，都不导入<br>
-- 拼团订单记录代理人机构<br>

# 报表系统
- 根据用户角色对应的报表权限，找到机构，通过机构关联订单<br>
- 报表机构关联，角色关联了机构Id，通过机构Id找到机构名称（sys_role_imp_org,imp_admin_dept）<br>

## 拼团
- 订单对应的代理人保存了机构名称（imp_order_ext_info.agent_org）<br>

## 盲盒
- 订单对应代理人（gb_store_xbox_order.recommender）,代理人表有（gb_marketing_activity_invitation_user.organization_name）<br>