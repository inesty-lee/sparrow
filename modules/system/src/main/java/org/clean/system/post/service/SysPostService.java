package org.clean.system.post.service;

import com.mybatisflex.core.paginate.Page;
import org.clean.system.post.dto.PostModifyDTO;
import org.clean.system.post.dto.PostSaveDTO;
import org.clean.system.post.entity.SysPost;
import org.clean.system.post.query.PostPageQuery;

import java.io.Serializable;
import java.util.List;

public interface SysPostService {

    Page<SysPost> pagePost(Page<SysPost> postPage, PostPageQuery postPageQuery);

    List<SysPost> listPost(PostPageQuery postPageQuery);

    void savePost(PostSaveDTO postSaveDTO);

    void updatePost(PostModifyDTO postModifyDTO);

    void deletePost(Serializable serializableId);
}
