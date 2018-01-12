## 2.1
第一个官方规范, 添加了RequestDispatcher, ServletContext等

## 2.2
- 成为J2EE平台的一部分
- Web 应用程序的引入
- 利用 Web Application Archive（WAR）来帮助用户发布 Web 应用程序
- 对 Response 中的缓存控制的能力(getBufferSize(),setBufferSize(), flushBuffer(), isCommitted())
- 按名字或相对路径从ServletContext中获得RequestDispatcher对象的能力
- 对国际化支持的提高
- welcome页面

[Servlet API 2.2 的新特征](https://www.ibm.com/developerworks/cn/java/servlet_new/ "Servlet API 2.2 的新特征")

## 2.3
- 需要JDK1.2或更高版本
- 增加FILTER机制
- 增加应用程序生命周期事件
- 增加新的国际化支持
- 增加有关inter-JAR依赖关系的规定
- 澄清了加载类的规则
- 增加新的错误和安全属性
- 废弃HttpUtils类
- 增加了各种各样有用的方法
- 扩展和澄清了几个DTD行为
- 其他有关Server开发商的有关说明改动

[Servlet 2.3：新特征](http://blog.csdn.net/yingluyexue/article/details/1518893 "Servlet 2.3：新特征")

## 2.4
- xml schema引入
- Servlet Request监听器
- Request Dispatcher变化(filter-mappering的dispatcher标签)
- 增强的国际化功能(locale-encoding-mapping-list标签)
- Login/Logout功能

[Servlet2.4新特性](http://blog.csdn.net/kangojian/article/details/6105100 "Servlet2.4新特性")

## 2.5
- 基于J2SE 5.0开发
- 支持annotation (@WebService,@WebMethod,@WebParam等)
- web.xml中的几处配置更加方便(wildcard通配符等)
- 去除了少数的限制(error-page设定status,RequestDispatcher.include设定响应头等)

[Servlet2.5 的新特征](https://yq.aliyun.com/wenji/14361 "Servlet2.5 的新特征")

## 3.0
- 新注解支持(@WebServlet,@WebFilter,@WebInitParam等等)
- 支持web模块(web-fragment.xml)
- Servlet异步处理
- 文件上传API简化

[Servlet 3.0 新特性详解](https://www.ibm.com/developerworks/cn/java/j-lo-servlet30/index.html "Servlet 3.0 新特性详解")

## 3.1
- 非阻塞式IO
- WebSocket支持

## 4.0
- HTTP/2支持(多路复用,二进制分帧,首部压缩,服务端推送)

![servlet历史版本](attachment/img/servlet-history.png)